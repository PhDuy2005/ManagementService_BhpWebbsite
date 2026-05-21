package com.DoAn1.ManagementService.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.DoAn1.ManagementService.domain.table.ThamSo;

@Repository
public interface ThamSoRepository extends JpaRepository<ThamSo, String> {
    @Query("select t from ThamSo t where t.configKey like concat('%-', :schoolYear, '-SID') order by t.configKey asc")
    List<ThamSo> findAllBySchoolYear(@Param("schoolYear") Integer schoolYear);
}
