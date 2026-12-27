package com.example.common_event.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor


public class AuthEventDTO {
        private UUID eventId;
        private UUID authUserId;
        private String email;
        private String username;
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String imageUrl;


}
