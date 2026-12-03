package com.example.guardiannewsfinalproject;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.List;

/**
 * Custom ListView adapter that binds Article objects to row views.
 */
public class ArticleAdapter extends BaseAdapter {
    /** Application or Activity context. */
    private final Context context;
    /** List of articles displayed in the ListView. */
    private final List<Article> articles;

    /**
     * Constructs an ArticleAdapter.
     *
     * @param context  The context used to inflate row layouts.
     * @param articles The list of articles to display.
     */
    public ArticleAdapter(Context context, List<Article> articles) {
        this.context = context;
        this.articles = articles;
    }

    @Override
    public int getCount() {
        return articles.size();
    }

    @Override
    public Object getItem(int position) {
        return articles.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_article, parent, false);
        }
        Article article = articles.get(position);
        TextView tvTitle = convertView.findViewById(R.id.tvItemTitle);
        TextView tvSection = convertView.findViewById(R.id.tvItemSection);

        tvTitle.setText(article.getTitle());
        tvSection.setText(article.getSection());
        return convertView;
    }
}