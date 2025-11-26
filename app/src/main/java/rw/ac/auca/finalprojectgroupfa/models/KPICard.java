package rw.ac.auca.finalprojectgroupfa.models;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

/**
 * Simple model describing a KPI tile shown on the dashboards.
 */
public class KPICard {
    private final String id;
    private final String title;
    private final String value;
    private final String subtitle;
    private final int iconResId;
    @Nullable
    private final Integer backgroundColorRes;
    @Nullable
    private final Integer textColorRes;

    public KPICard(String id,
                   String title,
                   String value,
                   String subtitle,
                   @DrawableRes int iconResId) {
        this(id, title, value, subtitle, iconResId, null, null);
    }

    public KPICard(String id,
                   String title,
                   String value,
                   String subtitle,
                   @DrawableRes int iconResId,
                   @Nullable @ColorRes Integer backgroundColorRes,
                   @Nullable @ColorRes Integer textColorRes) {
        this.id = id;
        this.title = title;
        this.value = value;
        this.subtitle = subtitle;
        this.iconResId = iconResId;
        this.backgroundColorRes = backgroundColorRes;
        this.textColorRes = textColorRes;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getValue() {
        return value;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public int getIconResId() {
        return iconResId;
    }

    @Nullable
    public Integer getBackgroundColorRes() {
        return backgroundColorRes;
    }

    @Nullable
    public Integer getTextColorRes() {
        return textColorRes;
    }
}

