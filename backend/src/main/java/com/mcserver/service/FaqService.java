package com.mcserver.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mcserver.dto.FaqRequest;
import com.mcserver.entity.Faq;
import com.mcserver.exception.BizException;
import com.mcserver.mapper.FaqMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FaqService {

    private final FaqMapper faqMapper;

    public List<Faq> list(String keyword, String category) {
        LambdaQueryWrapper<Faq> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Faq::getStatus, 1);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Faq::getQuestion, keyword).or().like(Faq::getAnswer, keyword));
        }
        if (category != null && !category.isBlank()) {
            wrapper.eq(Faq::getCategory, category);
        }
        wrapper.orderByAsc(Faq::getSortOrder);
        return faqMapper.selectList(wrapper);
    }

    public List<Faq> listAll() {
        return faqMapper.selectList(new LambdaQueryWrapper<Faq>().orderByAsc(Faq::getSortOrder));
    }

    public Faq create(FaqRequest req) {
        Faq faq = new Faq();
        faq.setQuestion(req.getQuestion());
        faq.setAnswer(req.getAnswer());
        faq.setCategory(req.getCategory());
        faq.setSortOrder(req.getSortOrder());
        faq.setStatus(req.getStatus());
        faqMapper.insert(faq);
        log.info("创建FAQ: id={}", faq.getId());
        return faq;
    }

    public Faq update(Long id, FaqRequest req) {
        Faq faq = faqMapper.selectById(id);
        if (faq == null) throw new BizException("FAQ不存在");
        faq.setQuestion(req.getQuestion());
        faq.setAnswer(req.getAnswer());
        faq.setCategory(req.getCategory());
        faq.setSortOrder(req.getSortOrder());
        faq.setStatus(req.getStatus());
        faqMapper.updateById(faq);
        log.info("更新FAQ: id={}", id);
        return faq;
    }

    public void delete(Long id) {
        if (faqMapper.selectById(id) == null) throw new BizException("FAQ不存在");
        faqMapper.deleteById(id);
        log.info("删除FAQ: id={}", id);
    }
}
