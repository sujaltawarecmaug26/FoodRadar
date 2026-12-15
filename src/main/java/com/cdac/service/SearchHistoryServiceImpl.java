package com.cdac.service;
import com.cdac.entities.SearchHistory;
import com.cdac.repository.SearchHistoryRepository;
import com.cdac.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SearchHistoryServiceImpl implements SearchHistoryService {
    private final SearchHistoryRepository historyRepo;
    private final UserRepository userRepo;
    @Override public List<SearchHistory> findMyHistory(String email) {
        var user = userRepo.findByEmailIgnoreCase(email).orElseThrow();
        return historyRepo.findTop30ByUserIdOrderByCreatedAtDesc(user.getId());
    }
}
