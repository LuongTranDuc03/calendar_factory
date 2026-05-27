package com.ptpm.calendar.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "members")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", unique = true, nullable = false)
    private String studentId;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    private String email;
    private String major;
    
    @Column(name = "position_role")
    private String position; // Dev, Test, Design...
    
    private String role; // Member, Leader
    private String level; // Trình độ: lv 1, lv 2, Chính thức
    private String color; // Màu thẻ trên lịch
    private String status; // Hoạt động, Đã nghỉ...

    // Additional fields mapped from UI requirements
    private String semester;
    private String phone;
    private String address;
    private String hometown;
    private Double gpa;
    
    @Column(columnDefinition = "TEXT")
    private String projects;

    @Column(name = "leave_date")
    private String leaveDate;
}
