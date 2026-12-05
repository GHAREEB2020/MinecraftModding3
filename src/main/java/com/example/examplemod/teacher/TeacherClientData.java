package com.example.examplemod.teacher;

public final class TeacherClientData {
    private static volatile TeacherNetworking.TeacherStatePacket state;

    private TeacherClientData() {}

    public static void accept(TeacherNetworking.TeacherStatePacket packet) {
        state = packet;
    }

    public static TeacherNetworking.TeacherStatePacket get(String teacherId) {
        TeacherNetworking.TeacherStatePacket current = state;
        return current != null && current.teacherId().equals(teacherId) ? current : null;
    }

    public static void clear() {
        state = null;
    }
}
