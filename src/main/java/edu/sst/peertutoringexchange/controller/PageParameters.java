package edu.sst.peertutoringexchange.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// Omitted parameters retain their defaults. A blank input binds to null and fails validation.
public class PageParameters {
    @NotNull @Min(0)
    private Integer page = 0;

    @NotNull @Min(1) @Max(100)
    private Integer size = 10;

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }
}
