package edu.kcg.m25w7497.business.service

import edu.kcg.m25w7497.business.domain.TestTree
import org.springframework.data.domain.Page

/**
 * test_tree Service interface
 *
 * @since 1.0 2025-01-09
 */
interface ITestTreeService {
    /**
     * Query test_tree
     *
     * @param id test_tree ID
     * @return test_tree
     */
    fun findById(id: Long?): TestTree?

    /**
     * Paginated query of test_tree list
     *
     * @param req test_tree
     * @return test_tree collection
     */
    fun findTestTreePage(req: TestTree?): Page<TestTree?>?

    /**
     * Query test_tree list
     *
     * @param req test_tree
     * @return test_tree collection
     */
    fun findTestTreeList(req: TestTree?): MutableList<TestTree?>?

    /**
     * Add test_tree
     *
     * @param testTree test_tree
     * @return result
     */
    fun save(testTree: TestTree?)

    /**
     * Batch delete test_tree
     *
     * @param ids IDs of test_tree to delete
     * @return result
     */
    fun deleteByIds(ids: MutableList<Long?>?)

    /**
     * Delete test_tree information
     *
     * @param id test_tree ID
     * @return result
     */
    fun deleteTestTreeById(id: Long?)
}