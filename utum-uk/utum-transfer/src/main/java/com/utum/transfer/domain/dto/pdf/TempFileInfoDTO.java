package com.utum.transfer.domain.dto.pdf;

import lombok.Data;

@Data
public class TempFileInfoDTO {

    private long st;
    private String id;
    private String path;
    private int lockedNum;

    public TempFileInfoDTO(String id, String path) {
        this.id = id;
        this.path = path;
        this.lockedNum = 0;
        this.st = System.currentTimeMillis();
    }

    public void lockedIncrease() {
        this.lockedNum++;
        this.st = System.currentTimeMillis();
    }
}
