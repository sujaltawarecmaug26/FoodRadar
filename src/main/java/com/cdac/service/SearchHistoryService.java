package com.cdac.service;
import com.cdac.entities.SearchHistory;
import java.util.List;
public interface SearchHistoryService {
    List<SearchHistory> findMyHistory(String email);
}
