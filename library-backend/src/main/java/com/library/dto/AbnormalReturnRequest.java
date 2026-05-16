package com.library.dto;

import lombok.Data;

@Data
public class AbnormalReturnRequest {
    private String barcode;
    private String type;
    private String detail;
}
