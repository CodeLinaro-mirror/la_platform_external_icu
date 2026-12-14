/* GENERATED SOURCE. DO NOT MODIFY. */
// © 2016 and later: Unicode, Inc. and others.
// License & terms of use: http://www.unicode.org/copyright.html
/*
 *******************************************************************************
 * Copyright (C) 1996-2010, International Business Machines Corporation and    *
 * others. All Rights Reserved.                                                *
 *******************************************************************************
 */

package android.icu.impl.data;

import android.icu.util.HebrewHoliday;
import android.icu.util.Holiday;
import java.util.ListResourceBundle;

@android.annotation.Hide // Only a subset of ICU is exposed in Android
public class HolidayBundle_iw_IL extends ListResourceBundle {
    private static final Holiday[] fHolidays = {
        HebrewHoliday.ROSH_HASHANAH,
        HebrewHoliday.YOM_KIPPUR,
        HebrewHoliday.HANUKKAH,
        HebrewHoliday.PURIM,
        HebrewHoliday.PASSOVER,
        HebrewHoliday.SHAVUOT,
        HebrewHoliday.SELIHOT,
    };

    private static final Object[][] fContents = {
        {"holidays", fHolidays},
    };

    @android.annotation.Hide // @hide Hide new API in Android temporarily
    @Override
    public synchronized Object[][] getContents() {
        return fContents;
    }
}
