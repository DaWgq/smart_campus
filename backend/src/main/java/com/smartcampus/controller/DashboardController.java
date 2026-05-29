package com.smartcampus.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.common.Result;
import com.smartcampus.entity.*;
import com.smartcampus.service.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final StudentService studentService;
    private final TeacherService teacherService;
    private final ClassInfoService classInfoService;
    private final CourseService courseService;
    private final AttendanceService attendanceService;

    public DashboardController(StudentService studentService, TeacherService teacherService,
                                ClassInfoService classInfoService, CourseService courseService,
                                AttendanceService attendanceService) {
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.classInfoService = classInfoService;
        this.courseService = courseService;
        this.attendanceService = attendanceService;
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("studentCount", studentService.count());
        data.put("teacherCount", teacherService.count());
        data.put("classCount", classInfoService.count());
        data.put("courseCount", courseService.count());
        return Result.ok(data);
    }

    @GetMapping("/charts")
    public Result<Map<String, Object>> charts() {
        Map<String, Object> data = new LinkedHashMap<>();

        // 性别分布
        List<Student> students = studentService.list();
        long maleCount = students.stream().filter(s -> "男".equals(s.getGender())).count();
        long femaleCount = students.stream().filter(s -> "女".equals(s.getGender())).count();
        List<Map<String, Object>> genderData = new ArrayList<>();
        genderData.add(Map.of("name", "男", "value", maleCount));
        genderData.add(Map.of("name", "女", "value", femaleCount));
        data.put("genderData", genderData);

        // 班级学生分布 (Top 10)
        Map<String, Long> classMap = students.stream()
                .filter(s -> s.getClassName() != null && !s.getClassName().isEmpty())
                .collect(Collectors.groupingBy(Student::getClassName, LinkedHashMap::new, Collectors.counting()));
        List<Map<String, Object>> classData = new ArrayList<>();
        classMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> classData.add(Map.of("name", e.getKey(), "value", e.getValue())));
        data.put("classData", classData);

        // 课程选课情况 (Top 8)
        List<Course> courses = courseService.list(new LambdaQueryWrapper<Course>()
                .gt(Course::getSelectedCount, 0)
                .orderByDesc(Course::getSelectedCount)
                .last("LIMIT 8"));
        List<Map<String, Object>> courseData = new ArrayList<>();
        for (Course c : courses) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", c.getCourseName());
            item.put("selected", c.getSelectedCount() != null ? c.getSelectedCount() : 0);
            item.put("max", c.getMaxStudents() != null ? c.getMaxStudents() : 50);
            courseData.add(item);
        }
        data.put("courseData", courseData);

        // 近期考勤概况 (最近7天)
        List<Map<String, Object>> attendTrend = new ArrayList<>();
        try {
            List<Attendance> attendList = attendanceService.list(new LambdaQueryWrapper<Attendance>()
                    .orderByDesc(Attendance::getAttendDate)
                    .last("LIMIT 500"));
            Map<String, Map<String, Long>> dateMap = new LinkedHashMap<>();
            for (Attendance a : attendList) {
                String date = a.getAttendDate() != null ? a.getAttendDate().toString() : "";
                dateMap.computeIfAbsent(date, k -> new LinkedHashMap<>());
                Map<String, Long> statusMap = dateMap.get(date);
                statusMap.merge(a.getStatus() != null ? a.getStatus() : "未知", 1L, Long::sum);
            }
            // 取最近7天并反转顺序
            List<String> sortedDates = new ArrayList<>(dateMap.keySet());
            Collections.reverse(sortedDates);
            int maxDays = Math.min(7, sortedDates.size());
            for (int i = 0; i < maxDays; i++) {
                String date = sortedDates.get(i);
                Map<String, Long> statusMap = dateMap.get(date);
                Map<String, Object> dayData = new LinkedHashMap<>();
                dayData.put("date", date);
                dayData.put("normal", statusMap.getOrDefault("出勤", 0L));
                dayData.put("late", statusMap.getOrDefault("迟到", 0L) + statusMap.getOrDefault("早退", 0L));
                dayData.put("absent", statusMap.getOrDefault("缺勤", 0L));
                dayData.put("leave", statusMap.getOrDefault("请假", 0L));
                attendTrend.add(dayData);
            }
        } catch (Exception ignored) {}
        data.put("attendTrend", attendTrend);

        return Result.ok(data);
    }
}
