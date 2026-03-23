package org.delcom.pam_2026_ifs23020_proyek1_fe.helper

class ConstHelper {
    enum class RouteNames(val path: String) {
        AuthLogin("auth/login"),
        AuthRegister("auth/register"),
        Home("home"),
        Profile("profile"),
        Events("sport-events"),
        EventsAdd("sport-events/add"),
        EventsDetail("sport-events/{eventId}"),
        EventsEdit("sport-events/{eventId}/edit"),
    }
}
