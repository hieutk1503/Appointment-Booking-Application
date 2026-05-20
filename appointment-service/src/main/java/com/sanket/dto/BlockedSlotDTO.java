package com.sanket.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BlockedSlotDTO {
    private Integer blockedSlotId;
    private Integer doctorId;
    private LocalDateTime blockedDateTime;
    private String reason;
}
