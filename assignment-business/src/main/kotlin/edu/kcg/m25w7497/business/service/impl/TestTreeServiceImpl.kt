package edu.kcg.m25w7497.business.service.impl

import edu.kcg.m25w7497.business.dao.TestTreeDao
import edu.kcg.m25w7497.business.domain.TestTree
import edu.kcg.m25w7497.business.service.ITestTreeService
import edu.kcg.m25w7497.common.core.page.PageDomain
import edu.kcg.m25w7497.common.core.page.TableSupport.buildPageRequest
import org.apache.commons.lang3.StringUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*
import javax.persistence.criteria.CriteriaBuilder
import javax.persistence.criteria.CriteriaQuery
import javax.persistence.criteria.Predicate
import javax.persistence.criteria.Root

/**
 * test_tree Service implementation
 *
 * @since 1.0 2025-01-09
 */
@Transactional(readOnly = true)
@Service
class TestTreeServiceImpl : ITestTreeService {
    @Autowired
    private val testTreeDao: TestTreeDao? = null

    /**
     * Query test_tree
     *
     * @param id test_tree ID
     * @return test_tree
     */
    override fun findById(id: Long?): TestTree? {
        return testTreeDao!!.findById(id).get()
    }

    /**
     * Paginated query of test_tree list
     *
     * @param req test_tree
     * @return test_tree
     */
    override fun findTestTreePage(req: TestTree?): Page<TestTree?>? {
        val example = formatQueryParams(req)
        val pageDomain = buildPageRequest()
        val pageable: Pageable = PageRequest.of(
            pageDomain.pageNo,
            Optional.ofNullable<Int?>(pageDomain.pageSize).orElse(PageDomain.DEFAULT_PAGE_SIZE),
            Sort.Direction.DESC,
            Optional.ofNullable<String?>(pageDomain.orderByColumn).orElse("id")
        )
        val page = testTreeDao!!.findAll(example, pageable)
        return page
    }


    //    @Override
    //    public List<TestTree> findTestTreeList(TestTree req) {
    //        // Construct Specification, dynamically generate query conditions
    //        Specification<TestTree> example = formatQueryParams(req);
    //
    //        // Get sort field and direction
    //        PageDomain pageDomain = TableSupport.buildPageRequest();
    //        String orderByColumn = Optional.ofNullable(pageDomain.getOrderByColumn()).orElse("id");
    ////        Sort.Direction sortDirection = Optional.ofNullable(pageDomain.getSortDirection()).orElse(Sort.Direction.DESC);
    //
    //        // Create sort object
    //        Sort sort = Sort.by(sortDirection, orderByColumn);
    //
    //        // Query all matching records, return List
    //        return testTreeDao.findAll(example, sort);
    //    }
    /**
     * Paginated query of test_tree list
     *
     * @param req test_tree
     * @return test_tree
     */
    override fun findTestTreeList(req: TestTree?): MutableList<TestTree?>? {
        val example = formatQueryParams(req)
        val list = testTreeDao!!.findAll(example, Sort.by(Sort.Direction.DESC, "id"))
        return list
    }

    private fun formatQueryParams(req: TestTree?): Specification<TestTree?> {
        val example: Specification<TestTree?> = object : Specification<TestTree?> {
            private val serialVersionUID = 1L

            override fun toPredicate(root: Root<TestTree?>, query: CriteriaQuery<*>, cb: CriteriaBuilder): Predicate? {
                val list: MutableList<Predicate?> = ArrayList<Predicate?>()
                if (null != req!!.id) {
                    val pre = cb.equal(root.get<Any?>("id").`as`<Long?>(Long::class.java), req.id)
                    list.add(pre)
                }
                if (null != req.pid) {
                    val pre = cb.equal(root.get<Any?>("pid").`as`<Long?>(Long::class.java), req.pid)
                    list.add(pre)
                }
                if (StringUtils.isNotBlank(req.name)) {
                    val pre = cb.like(root.get<Any?>("name").`as`<String?>(String::class.java), "%" + req.name + "%")
                    list.add(pre)
                }
                if (list.isEmpty()) {
                    return null
                }
                return cb.and(*list.toTypedArray<Predicate?>())
            }
        }
        return example
    }

    /**
     * Save (add/update) test_tree
     *
     * @param testTree test_tree
     * @return result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun save(testTree: TestTree?) {
        testTreeDao!!.save<TestTree?>(testTree)
    }


    /**
     * Batch delete test_tree
     *
     * @param ids IDs of test_tree to delete
     * @return result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteByIds(ids: MutableList<Long?>?) {
        val existBeans = testTreeDao!!.findAllById(ids)
        if (!existBeans.isEmpty()) {
            testTreeDao.deleteAll(existBeans)
        }
    }

    /**
     * Delete test_tree information
     *
     * @param id test_tree ID
     * @return result
     */
    @Transactional(rollbackFor = [Exception::class])
    override fun deleteTestTreeById(id: Long?) {
        testTreeDao!!.deleteById(id)
    }
}