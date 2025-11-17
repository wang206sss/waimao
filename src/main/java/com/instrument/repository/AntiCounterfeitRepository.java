package com.instrument.repository;

import com.instrument.entity.AntiCounterfeit;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface AntiCounterfeitRepository extends JpaRepository<AntiCounterfeit, Long> {

    /**
     * 检查防伪号是否已存在
     */
    boolean existsByCode(String code);

    /**
     * 根据状态统计数量
     */
    long countByStatus(AntiCounterfeit.AntiCounterfeitStatus status);

    /**
     * 统计今日查询次数大于0的数据
     */
    @Query("SELECT COUNT(a) FROM AntiCounterfeit a WHERE a.queryCount > :queryCount AND a.createTime >= :startOfDay")
    long countByQueryCountGreaterThanAndCreateTimeAfter(
            @Param("queryCount") int queryCount,
            @Param("startOfDay") LocalDateTime startOfDay);

    /**
     * 根据条件分页查询（支持动态条件）
     */
    @Override
    <S extends AntiCounterfeit> Page<S> findAll(Example<S> example, Pageable pageable);
}