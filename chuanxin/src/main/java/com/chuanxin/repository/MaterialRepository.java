package com.chuanxin.repository;

import com.chuanxin.entity.Material;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long>, JpaSpecificationExecutor<Material> {

    /** 管理端统计：下载总量 */
    @Query("select COALESCE(SUM(m.downloadCount), 0) from Material m")
    long sumDownloadCount();

    /** 管理端统计：课程资料数 Top3（原生 SQL 便于 LIMIT） */
    @Query(value = "SELECT course_id, COUNT(*) AS cnt FROM material GROUP BY course_id ORDER BY cnt DESC LIMIT 3", nativeQuery = true)
    List<Object[]> top3CourseByMaterialCount();

    /** 管理端统计：按类型分组计数 */
    @Query("select m.type, COUNT(m) from Material m GROUP BY m.type ORDER BY COUNT(m) DESC")
    List<Object[]> countGroupByType();

    /** 课程删除前检查：该课程下是否仍有资料 */
    long countByCourseId(Long courseId);

    /** 下载防刷计数（唯一索引兜底并发） */
    @Modifying
    @Query("update Material m set m.downloadCount = m.downloadCount + 1 where m.id = :id")
    int incrementDownloadCount(@Param("id") Long id);

    /** 感谢计数 */
    @Modifying
    @Query("update Material m set m.thanksCount = m.thanksCount + 1 where m.id = :id")
    int incrementThanksCount(@Param("id") Long id);

    /**
     * 热门榜：按「下载 + 2×感谢」热度加权排序，只取上架资料
     * （感谢权重高于下载，鼓励真实互助而非单纯刷下载）
     */
    @Query("select m from Material m where m.status = 0 " +
            "order by (m.downloadCount + 2 * m.thanksCount) desc, m.createdAt desc")
    List<Material> findHot(Pageable pageable);
}
