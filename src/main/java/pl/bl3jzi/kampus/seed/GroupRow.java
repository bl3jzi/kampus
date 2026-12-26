package pl.bl3jzi.kampus.seed;

import java.time.LocalTime;

record GroupRow(
        int courseId,
        String lecturer,
        int dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        String room,
        int capacity) {}
