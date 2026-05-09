package com.cnpc.shop.workorder.util;

import com.cnpc.shop.workorder.dto.AnnexDTO;
import com.cnpc.shop.workorder.vo.AnnexVO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @title: AnnexUtils
 * @Author: wangyangyang
 * @Data: 2025/4/22 9:07
 * @Version 1.0
 */
public class AnnexUtils {

    /**
     * 解析附件
     * @param annexList 附件集合
     * @return          解析结果
     */
    public static AnnexVO parseAnnexList(List<AnnexDTO> annexList) {
        // 处理传入列表为 null 的情况，将其转换为空列表
        List<AnnexDTO> safeList = annexList == null ? Collections.emptyList() : annexList;

        String url = safeList.stream()
                .map(AnnexDTO::getAnnexUrl)
                .collect(Collectors.joining("|"));

        String name = safeList.stream()
                .map(AnnexDTO::getAnnexName)
                .collect(Collectors.joining("|"));

        AnnexVO annexVO = new AnnexVO();
        annexVO.setAnnexUrl(url);
        annexVO.setAnnexName(name);
        return annexVO;
    }

    /**
     * 组装附件
     * @param annex     附件集合
     * @return          解析结果
     */
    public static List<AnnexDTO> combineAnnexes(AnnexVO annex) {
        if (annex == null) {
            return Collections.emptyList();
        }

        String urlStr = annex.getAnnexUrl();
        String nameStr = annex.getAnnexName();

        String[] urls = urlStr != null ? urlStr.split("\\|") : new String[0];
        String[] names = nameStr != null ? nameStr.split("\\|") : new String[0];

        int length = Math.min(urls.length, names.length);
        List<AnnexDTO> annexDTOList = new ArrayList<>();

        for (int i = 0; i < length; i++) {
            AnnexDTO dto = new AnnexDTO();
            dto.setAnnexUrl(urls[i]);
            dto.setAnnexName(names[i]);
            annexDTOList.add(dto);
        }

        return annexDTOList;
    }
}
