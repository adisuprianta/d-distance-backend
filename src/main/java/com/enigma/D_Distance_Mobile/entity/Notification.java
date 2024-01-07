package com.enigma.D_Distance_Mobile.entity;


import com.enigma.D_Distance_Mobile.constant.EColorNotif;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "t_notification")

public class Notification {
    @Id
    @GenericGenerator(name = "uuid", strategy = "uuid")
    @GeneratedValue(generator = "uuid")
    private String id;

    //User penerima notif
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
    private UserCredential userCredential;

    private LocalDateTime dateTime;
    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private EColorNotif eColorNotif;
}
