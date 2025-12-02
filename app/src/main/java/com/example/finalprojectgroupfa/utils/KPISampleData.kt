package com.example.finalprojectgroupfa.utils

import com.example.finalprojectgroupfa.R
import com.example.finalprojectgroupfa.models.KPICard

object KPISampleData {
    
    fun getCHWDashboardKPIs(): List<KPICard> {
        return listOf(
            KPICard(
                id = 1,
                title = "Total Patients",
                value = "1,234",
                subtitle = "+12% from last month",
                iconResId = R.drawable.ic_person
            ),
            KPICard(
                id = 2,
                title = "Pending Requests",
                value = "24",
                subtitle = "5 new today",
                iconResId = R.drawable.ic_pending
            ),
            KPICard(
                id = 3,
                title = "Active Consultations",
                value = "8",
                subtitle = "3 waiting for response",
                iconResId = R.drawable.ic_consultation
            ),
            KPICard(
                id = 4,
                title = "Completed Today",
                value = "15",
                subtitle = "+3 from yesterday",
                iconResId = R.drawable.ic_check_circle
            )
        )
    }
    
    fun getDoctorDashboardKPIs(): List<KPICard> {
        return listOf(
            KPICard(
                id = 1,
                title = "Pending Requests",
                value = "18",
                subtitle = "5 urgent cases",
                iconResId = R.drawable.ic_pending
            ),
            KPICard(
                id = 2,
                title = "Active Encounters",
                value = "7",
                subtitle = "3 in progress",
                iconResId = R.drawable.ic_consultation
            ),
            KPICard(
                id = 3,
                title = "Patients Today",
                value = "23",
                subtitle = "+5 from yesterday",
                iconResId = R.drawable.ic_person
            ),
            KPICard(
                id = 4,
                title = "Follow-ups",
                value = "12",
                subtitle = "3 overdue",
                iconResId = R.drawable.ic_calendar
            )
        )
    }
}
