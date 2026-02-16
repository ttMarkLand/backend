package com.example.demo.domain.counselor.repository;

import com.example.demo.domain.counselor.entity.KrHoliday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface KrHolidayRepository extends JpaRepository<KrHoliday, LocalDate> {

    // [from, to] 날짜 범위의 공휴일 행들을 가져옴, AUTO refresh할 때 “해당 기간의 공휴일을 메모리에 로드”해서, 날짜별로 공휴일인지 판단
    // SELECT * FROM kr_holiday WHERE holiday_date BETWEEN ? AND ?;
    List<KrHoliday> findByHolidayDateBetween(LocalDate from, LocalDate to);

    // [from, to] 범위 공휴일 데이터를 한 번에 삭제 = “롤링 90일 범위”를 최신 API 결과로 통째로 갈아끼우기
    // DELETE FROM kr_holiday WHERE holiday_date BETWEEN ? AND ?;
    void deleteByHolidayDateBetween(LocalDate from, LocalDate to);

    // 특정 날짜가 공휴일로 등록돼 있는지 존재 여부만 빠르게 체크
    //SELECT 1 FROM kr_holiday WHERE holiday_date = ? LIMIT 1;
    boolean existsByHolidayDate(LocalDate date);
}
