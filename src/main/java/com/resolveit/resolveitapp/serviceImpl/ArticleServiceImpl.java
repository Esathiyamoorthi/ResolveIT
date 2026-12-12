package com.resolveit.resolveitapp.serviceImpl;

import com.resolveit.resolveitapp.dto.ArticleRequest;
import com.resolveit.resolveitapp.dto.ArticleResponse;
import com.resolveit.resolveitapp.entity.Article;
import com.resolveit.resolveitapp.entity.User;
import com.resolveit.resolveitapp.exception.InvalidCredentialsException;
import com.resolveit.resolveitapp.exception.TicketNotFoundException;
import com.resolveit.resolveitapp.mapper.ArticleMapper;
import com.resolveit.resolveitapp.repository.ArticleRepository;
import com.resolveit.resolveitapp.repository.UserRepository;
import com.resolveit.resolveitapp.service.ArticleService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ArticleServiceImpl implements ArticleService {

    private static final Set<String> STOP =
            Set.of("the", "and", "not", "for", "are", "with", "has", "have", "how", "why", "what");

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final ArticleMapper articleMapper;

    public ArticleServiceImpl(ArticleRepository articleRepository,
                              UserRepository userRepository,
                              ArticleMapper articleMapper) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
        this.articleMapper = articleMapper;
    }

    private Article find(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new TicketNotFoundException("Article not found"));
    }

    private void apply(Article a, ArticleRequest r) {
        a.setTitle(r.getTitle().trim());
        a.setCategory(r.getCategory().trim());
        a.setContent(r.getContent().trim());
    }

    private int score(Article a, String[] terms) {
        String text = (a.getTitle() + " " + a.getCategory() + " " + a.getContent()).toLowerCase();
        int s = 0;
        for (String t : terms) {
            if (t.length() > 2 && !STOP.contains(t) && text.contains(t)) s++;
        }
        return s;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleResponse> search(String q) {
        List<Article> all = articleRepository.findAllByOrderByUpdatedAtDesc();
        if (q == null || q.isBlank()) {
            return all.stream().map(articleMapper::toDto).toList();
        }
        String[] terms = q.toLowerCase().trim().split("\\s+");
        return all.stream()
                .map(a -> Map.entry(a, score(a, terms)))
                .filter(e -> e.getValue() > 0)
                .sorted((x, y) -> y.getValue() - x.getValue())
                .map(e -> articleMapper.toDto(e.getKey()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleResponse get(Long id) {
        return articleMapper.toDto(find(id));
    }

    @Override
    @Transactional
    public ArticleResponse create(ArticleRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User author = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
        Article article = new Article();
        apply(article, request);
        article.setAuthor(author);
        return articleMapper.toDto(articleRepository.saveAndFlush(article));
    }

    @Override
    @Transactional
    public ArticleResponse update(Long id, ArticleRequest request) {
        Article article = find(id);
        apply(article, request);
        return articleMapper.toDto(articleRepository.saveAndFlush(article));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        articleRepository.delete(find(id));
    }
}
