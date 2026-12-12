package com.resolveit.resolveitapp.service;

import com.resolveit.resolveitapp.dto.ArticleRequest;
import com.resolveit.resolveitapp.dto.ArticleResponse;
import java.util.List;

public interface ArticleService {
    List<ArticleResponse> search(String q);
    ArticleResponse get(Long id);
    ArticleResponse create(ArticleRequest request);
    ArticleResponse update(Long id, ArticleRequest request);
    void delete(Long id);
}
