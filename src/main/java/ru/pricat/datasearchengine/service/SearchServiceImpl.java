package ru.pricat.datasearchengine.service;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.NativeQueryBuilder;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.stereotype.Service;
import ru.pricat.datasearchengine.model.PriceItemDocument;
import ru.pricat.datasearchengine.repository.PriceListCurrentStateRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SearchServiceImpl implements SearchService {

    final ElasticsearchOperations elasticsearchOperations;

    final PriceListCurrentStateRepository stateRepository;

    @Override
    public Page<PriceItemDocument> search(String query, String company, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            return new PageImpl<>(List.of(), pageable, 0);
        }
        String cleanQuery = query.trim().toLowerCase();
        NativeQuery exactMatchQuery = NativeQuery.builder()
                .withQuery(q -> q
                        .term(t -> t.field("id.keyword").value(cleanQuery))
                )
                .withPageable(pageable)
                .build();
        var exactResults = elasticsearchOperations.search(exactMatchQuery,
                PriceItemDocument.class);
        if (exactResults.getTotalHits() > 0) {
            List<PriceItemDocument> content = exactResults.getSearchHits().stream()
                    .map(SearchHit::getContent)
                    .collect(Collectors.toList());
            return new PageImpl<>(content, pageable, exactResults.getTotalHits());
        }
        NativeQueryBuilder fullTextQuery = NativeQuery.builder()
                .withQuery(q -> q
                        .multiMatch(mm -> mm
                                .query(query)
                                .fields("id", "productName", "description", "supplierCode")
                        )
                )
                .withPageable(pageable);
        if (company != null && !company.trim().isEmpty()) {
            fullTextQuery = fullTextQuery.withFilter(f -> f
                    .term(t -> t.field("companyId").value(company.trim()))
            );
        }
        NativeQuery searchQuery = fullTextQuery.build();
        var response = elasticsearchOperations.search(searchQuery,
                PriceItemDocument.class);
        long total = response.getTotalHits();
        List<PriceItemDocument> content = response.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());

        return new PageImpl<>(content, pageable, total);
    }

    @Override
    public List<String> getAllCompanies() {
        return stateRepository.findDistinctCompanies();
    }
}