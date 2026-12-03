package com.example.guardiannewsfinalproject;

import java.io.Serializable;

/**
 * Represents a news article retrieved from The Guardian API or stored in the local database.
 */
public class Article implements Serializable {
    /** Database row ID for saved articles. */
    private long id;
    /** Title of the news article. */
    private String title;
    /** Web URL pointing to the full article. */
    private String url;
    /** News section category (e.g., Technology, World news). */
    private String section;

    /**
     * Constructs an Article without a database ID (used for live search results).
     *
     * @param title   The headline of the article.
     * @param url     The web URL of the article.
     * @param section The section name of the article.
     */
    public Article(String title, String url, String section) {
        this.title = title;
        this.url = url;
        this.section = section;
    }

    /**
     * Constructs an Article with a database ID (used for saved favourites).
     *
     * @param id      The SQLite primary key ID.
     * @param title   The headline of the article.
     * @param url     The web URL of the article.
     * @param section The section name of the article.
     */
    public Article(long id, String title, String url, String section) {
        this.id = id;
        this.title = title;
        this.url = url;
        this.section = section;
    }

    /** @return The database ID of the article. */
    public long getId() { return id; }

    /** @return The article headline. */
    public String getTitle() { return title; }

    /** @return The article web URL. */
    public String getUrl() { return url; }

    /** @return The article section name. */
    public String getSection() { return section; }
}