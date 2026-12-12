package com.resolveit.resolveitapp.mapper;

import com.resolveit.resolveitapp.dto.ArticleResponse;
import com.resolveit.resolveitapp.entity.Article;
import org.springframework.stereotype.Component;

@Component
public class ArticleMapper {

    public ArticleResponse toDto(Article a) {
        ArticleResponse r = new ArticleResponse();
        r.setId(a.getId());
        r.setTitle(a.getTitle());
        r.setCategory(a.getCategory());
        r.setContent(a.getContent());
        r.setAuthorName(a.getAuthor().getFullName());
        r.setCreatedAt(a.getCreatedAt());
        r.setUpdatedAt(a.getUpdatedAt());
        return r;
    }
}
