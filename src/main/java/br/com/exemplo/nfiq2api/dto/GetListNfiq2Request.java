package br.com.exemplo.nfiq2api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class GetListNfiq2Request {

    @NotEmpty
    @Size(min = 1, max = 10)
    private List<@Valid @NotNull GetListNfiq2RequestItem> images;

    public List<GetListNfiq2RequestItem> getImages() {
        return images;
    }

    public void setImages(List<GetListNfiq2RequestItem> images) {
        this.images = images;
    }
}
