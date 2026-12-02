package iuh.wwwprogramming.service;

import iuh.wwwprogramming.dto.NewsDTO;
import iuh.wwwprogramming.dto.VoucherDTO;

import java.util.List;

public interface HomeContentService {

    List<NewsDTO> getFeaturedNews(int limit);

    List<VoucherDTO> getActiveVouchers();

    List<VoucherDTO> getActiveVouchers(Boolean isWeekendOverride, String customerTier, boolean hasUsedPinkyNew);

    long getTotalActiveProducts();

    long getTotalCategories();
}
