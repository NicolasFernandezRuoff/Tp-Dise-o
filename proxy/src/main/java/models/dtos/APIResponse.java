package main.java.models.dtos;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class APIResponse {

    @JsonProperty("current_page")
    private int currentPage;

    @JsonProperty("data")
    private List<HechoOutputDTO> data;

    @JsonProperty("first_page_url")
    private String firstPageUrl;

    @JsonProperty("from")
    private int from;

    @JsonProperty("last_page")
    private int lastPage;

    @JsonProperty("last_page_url")
    private String lastPageUrl;

    @JsonProperty("next_page_url")
    private String nextPageUrl;

    @JsonProperty("path")
    private String path;

    @JsonProperty("per_page")
    private String perPage;

    @JsonProperty("prev_page_url")
    private String prevPageUrl;

    @JsonProperty("to")
    private int to;

    @JsonProperty("total")
    private int total;



}
/*
    "current_page": 1,
    "data": []
    "first_page_url": "https://api-ddsi.disilab.ar/public/api/desastres?page=1",
    "from": 1,
    "last_page": 588,
    "last_page_url": "https://api-ddsi.disilab.ar/public/api/desastres?page=588",
    "next_page_url": "https://api-ddsi.disilab.ar/public/api/desastres?page=2",
    "path": "https://api-ddsi.disilab.ar/public/api/desastres",
    "per_page": 10,
    "prev_page_url": null,
    "to": 10,
    "total": 5872
 */