package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.HotSearch;
import com.olivia.demotest2.repository.HotSearchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HotSearchService {

    @Autowired
    private HotSearchRepository hotSearchRepository;

    // 增加搜索关键词的搜索次数
    public void incrementSearchCount(String searchTerm) {
        HotSearch hotSearch = hotSearchRepository.findBySearchTerm(searchTerm)
                .orElse(new HotSearch(searchTerm, 0));  // 如果没有找到，创建一个新的
        hotSearch.setSearchCount(hotSearch.getSearchCount() + 1);
        hotSearchRepository.save(hotSearch);
    }

    // 获取热搜榜单（前10个）
    public List<HotSearch> getHotSearches() {
        return hotSearchRepository.findTop10ByOrderBySearchCountDesc();
    }
}
