package com.wzz.pinyinsearch.mixin;

import com.mojang.logging.LogUtils;
import com.wzz.pinyinsearch.core.PinyinSearchHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.client.searchtree.FullTextSearchTree;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        value = {FullTextSearchTree.class},
        remap = false
)
public abstract class SearchTreeFullTextMixin<T> {
    @Unique
    private PinyinSearchHelper<T> pinyinSearch$helper;
    @Unique
    private boolean pinyinSearch$initialized = false;
    @Unique
    private List<T> pinyinSearch$allItems;

    public SearchTreeFullTextMixin() {
    }

    @Unique
    private void pinyinSearch$ensureInitialized() {
        if (!this.pinyinSearch$initialized) {
            this.pinyinSearch$initialized = true;
            this.pinyinSearch$helper = new PinyinSearchHelper<>((item) -> {
                if (item instanceof ItemStack stack) {
                    try {
                        return stack.getHoverName().getString();
                    } catch (Exception var3) {
                        throw new RuntimeException(var3);
                    }
                } else {
                    return "";
                }
            }, (item) -> {
                if (item instanceof ItemStack stack) {
                    String id;
                    try {
                        id = stack.getItem().toString();
                    } catch (Exception var4) {
                        throw new RuntimeException(var4);
                    }

                    System.out.println(id);
                    if (id.startsWith("Item{") && id.endsWith("}")) {
                        id = id.substring(5, id.length() - 1);
                    }

                    return id;
                } else {
                    return "";
                }
            });
        }

    }

    @Inject(
            method = {"<init>"},
            at = {@At("RETURN")}
    )
    private void onInit(Function<T, Stream<String>> p_235155_, Function<T, Stream<ResourceLocation>> p_235156_, List<T> p_235157_, CallbackInfo ci) {
        this.pinyinSearch$allItems = p_235157_;
    }

    @Inject(
            method = {"searchPlainText"},
            at = {@At("HEAD")},
            cancellable = true
    )
    protected void onSearchPlainText(String searchText, CallbackInfoReturnable<List<T>> cir) {
        if (searchText != null && !searchText.isEmpty()) {
            if (!PinyinSearchHelper.containsChinese(searchText)) {
                if (searchText.matches("^[a-zA-Z0-9\\s@]+$")) {
                    if (this.pinyinSearch$allItems != null && !this.pinyinSearch$allItems.isEmpty()) {
                        this.pinyinSearch$ensureInitialized();
                        this.pinyinSearch$helper.buildCache(this.pinyinSearch$allItems);
                        List<T> results = new ArrayList<>();

                        for (T item : this.pinyinSearch$allItems) {
                            if (this.pinyinSearch$helper.matches(item, searchText)) {
                                results.add(item);
                            }
                        }

                        cir.setReturnValue(results);
                    } else {
                        LogUtils.getLogger().warn("The item stacks list is empty.Has already skip the search.");
                    }
                }
            }
        }
    }
}