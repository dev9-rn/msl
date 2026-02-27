package com.scube.msl.activities;

import android.content.Context;
import android.graphics.Color;

import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.DayViewDecorator;
import com.prolificinteractive.materialcalendarview.DayViewFacade;
import com.prolificinteractive.materialcalendarview.spans.DotSpan;

import java.util.Collection;
import java.util.HashSet;

/**
 * Created by Pallavi on 07/31/2019.
 */
class EventDecorator implements DayViewDecorator {
    private static final int color2 = Color.parseColor("#FFFFFF");
    private final HashSet<CalendarDay> dates;

    public EventDecorator(Collection<CalendarDay> dates, Context context) {
        this.dates = new HashSet<>(dates);
    }

    @Override
    public boolean shouldDecorate(CalendarDay day) {
        return dates.contains(day);
    }

    @Override
    public void decorate(DayViewFacade view) {
        view.addSpan(new DotSpan(5, color2));
    }
}