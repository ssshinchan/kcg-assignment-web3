package edu.kcg.m25w7497.business.dao

import edu.kcg.m25w7497.business.domain.TestTree
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

/**
 * test_tree Dao interface
 *
 * @since 1.0 2025-01-09
 */
@Repository
interface TestTreeDao : JpaRepository<TestTree?, Long?>, JpaSpecificationExecutor<TestTree?>