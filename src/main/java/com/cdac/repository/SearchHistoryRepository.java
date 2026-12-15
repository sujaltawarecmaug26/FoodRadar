package com.cdac.repository;
import com.cdac.entities.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SearchHistoryRepository extends JpaRepository<SearchHistory,Long> {
    List<SearchHistory> findTop30ByUserIdOrderByCreatedAtDesc(Long userId);
    long count();
}
