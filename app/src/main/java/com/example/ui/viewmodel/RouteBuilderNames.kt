package com.example.ui.viewmodel

import com.example.R
import com.example.util.AppLocaleHelper

/**
 * Polish P4: names the planner gives to points it creates ("Start (km 3,2)", "Overnatning",
 * "Etapeslut Dag 2") and the time estimate, in the app's language instead of hard-coded Danish.
 */
internal fun RouteBuilderViewModel.plannerText(resId: Int, vararg args: Any): String =
    AppLocaleHelper.str(getApplication(), resId, *args)

/** A km value with one decimal in the app's locale ("12,3" in Danish and German, "12.3" in English). */
internal fun RouteBuilderViewModel.plannerKm(km: Double): String =
    String.format(AppLocaleHelper.getCurrentLocale(getApplication()), "%.1f", km)

/** "ca. 2 t 15 min" / "ca. 40 min" for a duration in whole minutes. */
internal fun RouteBuilderViewModel.plannerDuration(totalMinutes: Int): String =
    if (totalMinutes >= 60) plannerText(R.string.planner_time_estimate_h_m_fmt, totalMinutes / 60, totalMinutes % 60)
    else plannerText(R.string.planner_time_estimate_m_fmt, totalMinutes)
