package com.project.linkedIn.connection_service.event;

import lombok.Builder;
import lombok.Data;
import lombok.extern.jackson.Jacksonized;

@Data
@Builder
@Jacksonized
public class AcceptConnectionRequestEvent {

    private Long senderId;
    private Long receiverId;
}
