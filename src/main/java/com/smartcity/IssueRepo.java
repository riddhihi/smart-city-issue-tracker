package com.smartcity;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IssueRepo extends JpaRepository<Issue,Long>{
	List<Issue> findAllByOrderByCreatedAtDesc();
	List<Issue> findByCategoryOrderByCreatedAtDesc(Category category);
	List<Issue> findByReporterOrderByCreatedAtDesc(User reporter);

}
