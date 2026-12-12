package com.example.dto.response;

import lombok.*;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavedJobResponse {


        private Long id;

        private Long candidateId;


        private Long jobId;


        private LocalDateTime savedAt;

    }



