/*     */ package com.wzz.pinyinsearch.core;
/*     */ 
/*     */ import com.github.promeg.pinyinhelper_fork2.Pinyin;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Collection;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import java.util.function.Function;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class PinyinSearchHelper<T>
/*     */ {
/*  16 */   private final Map<T, PinyinInfo> pinyinCache = new HashMap<>();
/*     */   
/*     */   private final Function<T, String> displayNameGetter;
/*     */   
/*     */   private final Function<T, String> idGetter;
/*     */   
/*     */   public static class PinyinInfo
/*     */   {
/*     */     public final String fullPinyin;
/*     */     public final String initials;
/*     */     public final String nospace;
/*     */     
/*     */     public PinyinInfo(String fullPinyin, String initials, String nospace) {
/*  29 */       this.fullPinyin = fullPinyin;
/*  30 */       this.initials = initials;
/*  31 */       this.nospace = nospace;
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   public static class SearchFilter
/*     */   {
/*     */     public final String searchText;
/*     */     
/*     */     public final String modFilter;
/*     */     
/*     */     public SearchFilter(String searchText, String modFilter) {
/*  43 */       this.searchText = searchText;
/*  44 */       this.modFilter = modFilter;
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public PinyinSearchHelper(Function<T, String> displayNameGetter, Function<T, String> idGetter) {
/*  54 */     this.displayNameGetter = displayNameGetter;
/*  55 */     this.idGetter = idGetter;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void buildCache(Collection<T> items) {
/*  62 */     this.pinyinCache.clear();
/*  63 */     for (T item : items) {
/*  64 */       String displayName = this.displayNameGetter.apply(item);
/*  65 */       PinyinInfo pinyinInfo = convertToPinyinInfo(displayName);
/*  66 */       this.pinyinCache.put(item, pinyinInfo);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public PinyinInfo getPinyinInfo(T item) {
/*  74 */     return this.pinyinCache.get(item);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static PinyinInfo convertToPinyinInfo(String text) {
/*  81 */     if (text == null || text.isEmpty()) {
/*  82 */       return new PinyinInfo("", "", "");
/*     */     }
/*     */     
/*     */     try {
/*  86 */       String fullPinyin = Pinyin.toPinyin(text, " ").toLowerCase();
/*  87 */       StringBuilder initials = new StringBuilder();
/*  88 */       StringBuilder nospace = new StringBuilder();
/*     */       
/*  90 */       for (char c : text.toCharArray()) {
/*  91 */         if (Pinyin.isChinese(c)) {
/*  92 */           String pinyin = Pinyin.toPinyin(c).toLowerCase();
/*  93 */           if (!pinyin.isEmpty()) {
/*  94 */             initials.append(pinyin.charAt(0));
/*  95 */             nospace.append(pinyin);
/*     */           } 
/*     */         } else {
/*  98 */           initials.append(Character.toLowerCase(c));
/*  99 */           nospace.append(Character.toLowerCase(c));
/*     */         } 
/*     */       } 
/*     */       
/* 103 */       return new PinyinInfo(fullPinyin, initials.toString(), nospace.toString());
/*     */     }
/* 105 */     catch (Exception e) {
/* 106 */       return new PinyinInfo(text.toLowerCase(), text.toLowerCase(), text.toLowerCase());
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static boolean containsChinese(String text) {
/* 114 */     if (text == null) return false; 
/* 115 */     for (char c : text.toCharArray()) {
/* 116 */       if (Pinyin.isChinese(c)) {
/* 117 */         return true;
/*     */       }
/*     */     } 
/* 120 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static SearchFilter parseModFilter(String searchText) {
/* 127 */     if (searchText == null || searchText.trim().isEmpty()) {
/* 128 */       return new SearchFilter("", null);
/*     */     }
/*     */     
/* 131 */     String trimmed = searchText.trim();
/*     */     
/* 133 */     int atIndex = trimmed.indexOf('@');
/* 134 */     if (atIndex != -1) {
/* 135 */       String modPart = trimmed.substring(atIndex + 1);
/* 136 */       String textPart = trimmed.substring(0, atIndex).trim();
/* 137 */       String modName = normalizeModName(modPart.toLowerCase());
/* 138 */       return new SearchFilter(textPart, modName);
/*     */     } 
/*     */     
/* 141 */     return new SearchFilter(trimmed, null);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static String normalizeModName(String modName) {
/* 148 */     switch (modName) { case "mc": case "minec": case "minecraft": case "forge":  }  return 
/*     */ 
/*     */       
/* 151 */       modName;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public boolean matches(T item, String searchText) {
/* 159 */     SearchFilter filter = parseModFilter(searchText);
/*     */     
/* 161 */     if (filter.modFilter != null) {
/* 162 */       String str = this.idGetter.apply(item);
/* 163 */       if (str == null || !str.toLowerCase().contains(filter.modFilter)) {
/* 164 */         return false;
/*     */       }
/*     */     } 
/*     */     
/* 168 */     if (filter.searchText.isEmpty()) {
/* 169 */       return true;
/*     */     }
/*     */     
/* 172 */     String lowerSearch = filter.searchText.toLowerCase().trim();
/*     */ 
/*     */     
/* 175 */     String id = this.idGetter.apply(item);
/* 176 */     if (id != null && id.toLowerCase().contains(lowerSearch)) {
/* 177 */       return true;
/*     */     }
/*     */ 
/*     */     
/* 181 */     String displayName = this.displayNameGetter.apply(item);
/* 182 */     if (displayName != null && displayName.toLowerCase().contains(lowerSearch)) {
/* 183 */       return true;
/*     */     }
/*     */ 
/*     */     
/* 187 */     PinyinInfo pinyinInfo = this.pinyinCache.get(item);
/* 188 */     if (pinyinInfo != null) {
/*     */       
/* 190 */       if (pinyinInfo.fullPinyin.contains(lowerSearch)) {
/* 191 */         return true;
/*     */       }
/*     */       
/* 194 */       if (pinyinInfo.initials.contains(lowerSearch)) {
/* 195 */         return true;
/*     */       }
/*     */       
/* 198 */       if (pinyinInfo.nospace.contains(lowerSearch)) {
/* 199 */         return true;
/*     */       }
/*     */ 
/*     */       
/* 203 */       String[] searchWords = lowerSearch.split("\\s+");
/* 204 */       String[] pinyinWords = pinyinInfo.fullPinyin.split("\\s+");
/*     */       
/* 206 */       if (searchWords.length > 1 && pinyinWords.length >= searchWords.length) {
/* 207 */         boolean allMatch = true;
/* 208 */         for (String searchWord : searchWords) {
/* 209 */           boolean found = false;
/* 210 */           for (String pinyinWord : pinyinWords) {
/* 211 */             if (pinyinWord.startsWith(searchWord)) {
/* 212 */               found = true;
/*     */               break;
/*     */             } 
/*     */           } 
/* 216 */           if (!found) {
/* 217 */             allMatch = false;
/*     */             break;
/*     */           } 
/*     */         } 
/* 221 */         if (allMatch) {
/* 222 */           return true;
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 227 */     return false;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public List<T> filter(Collection<T> items, String searchText) {
/* 234 */     List<T> result = new ArrayList<>();
/* 235 */     for (T item : items) {
/* 236 */       if (matches(item, searchText)) {
/* 237 */         result.add(item);
/*     */       }
/*     */     } 
/* 240 */     return result;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void clearCache() {
/* 247 */     this.pinyinCache.clear();
/*     */   }
/*     */ }


/* Location:              C:\Users\Administrator\Downloads\PinyinSearch1.21.1-1.21.9-1.0.jar!\com\wzz\pinyinsearch\core\PinyinSearchHelper.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */