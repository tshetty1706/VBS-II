package com.vbs.demo.models;

//will show when user signed up
//will show if the balance is less than 1000 then it will send warning message
//updation
//temporarily suspended and deleted part

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

public class History {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @Column(nullable = false)
    String description;

    @Column(nullable = false)
    int userId;

    @Column(nullable = false)
    String role;

    @CreationTimestamp
    @Column(nullable = false,updatable = false)
    LocalDateTime date;
}
