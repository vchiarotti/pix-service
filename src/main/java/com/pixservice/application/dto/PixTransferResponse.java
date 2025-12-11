package com.pixservice.application.dto;

import com.pixservice.domain.pix.PixTransferStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PixTransferResponse {
    private String endToEndId;
    private PixTransferStatus status;
}



