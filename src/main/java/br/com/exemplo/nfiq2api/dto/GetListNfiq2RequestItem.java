package br.com.exemplo.nfiq2api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class GetListNfiq2RequestItem {

    @NotBlank
    private String wsqBase64;

    @Min(0)
    private int fingerPosition = 0;

    @Min(1)
    private int ppi = 500;

    public String getWsqBase64() {
        return wsqBase64;
    }

    public void setWsqBase64(String wsqBase64) {
        this.wsqBase64 = wsqBase64;
    }

    public int getFingerPosition() {
        return fingerPosition;
    }

    public void setFingerPosition(int fingerPosition) {
        this.fingerPosition = fingerPosition;
    }

    public int getPpi() {
        return ppi;
    }

    public void setPpi(int ppi) {
        this.ppi = ppi;
    }
}
