package com.nyimbonahistoria;

import java.util.Map;
import java.util.Objects;

public class Hymn {

    private final int number;
    private final Map<String, String> titles;
    private final String category;
    private final int verseCount;
    private final String htmlContent;   // ← new
    private boolean favorite;

    public Hymn(int number, Map<String, String> titles, String category,
                int verseCount, String htmlContent) {
        this.number      = number;
        this.titles      = titles;
        this.category    = category;
        this.verseCount  = verseCount;
        this.htmlContent = htmlContent;
        this.favorite    = false;
    }

    public int getNumber()                 { return number; }
    public Map<String, String> getTitles() { return titles; }
    public String getCategory()            { return category; }
    public int getVerseCount()             { return verseCount; }
    public String getHtmlContent()         { return htmlContent; }  // ← new
    public boolean isFavorite()            { return favorite; }
    public void setFavorite(boolean fav)   { this.favorite = fav; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Hymn)) return false;
        Hymn other = (Hymn) o;
        return number     == other.number
                && verseCount == other.verseCount
                && favorite   == other.favorite
                && Objects.equals(titles,       other.titles)
                && Objects.equals(category,     other.category)
                && Objects.equals(htmlContent,  other.htmlContent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number, titles, category, verseCount, htmlContent, favorite);
    }
}