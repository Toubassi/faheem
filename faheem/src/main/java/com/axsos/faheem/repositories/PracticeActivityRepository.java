package com.axsos.faheem.repositories;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import com.axsos.faheem.models.PracticeActivity;

public interface PracticeActivityRepository extends CrudRepository<PracticeActivity, Long> {
    // Only distinct dates are needed for the streak.
    @Query("select distinct cast(activity.completedAt as LocalDate) from PracticeActivity activity where activity.student.id = :studentId")
    List<LocalDate> activeDates(Long studentId);
}
