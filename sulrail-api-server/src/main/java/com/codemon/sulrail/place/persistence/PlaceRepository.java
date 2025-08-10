package com.codemon.sulrail.place.persistence;

import com.codemon.sulrail.place.domain.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaceRepository extends JpaRepository<Place, Long> {
    @Query(value = """
        WITH ranked_reviews AS (
          SELECT
            r.review_id,
            r.placd_id              AS place_id,            -- 주의: placd_id (오타 컬럼명 유지)
            r.created_at,
            COALESCE(r.like_count, 0) AS like_cnt,
            ROW_NUMBER() OVER (
              PARTITION BY r.placd_id
              ORDER BY COALESCE(r.like_count, 0) DESC,
                       r.created_at DESC,
                       r.review_id ASC
            ) AS review_rn
          FROM review r
          WHERE r.is_deleted = 0
            AND r.placd_id IN (:placeIds)
        ),
        ranked_place_images AS (
          SELECT
            rr.place_id,
            ri.review_id,
            ri.review_image_id AS image_id,
            ri.sequence        AS img_seq,
            ri.url             AS img_url,
            ROW_NUMBER() OVER (
              PARTITION BY rr.place_id
              -- ✅ 리뷰 랭킹을 그대로 따르면서, 각 리뷰의 맨 앞 이미지부터
              ORDER BY rr.review_rn ASC, ri.sequence ASC, ri.review_image_id ASC
            ) AS place_img_rn
          FROM ranked_reviews rr
          JOIN review_image ri
            ON ri.review_id = rr.review_id
           AND ri.is_deleted = 0
        )
        SELECT
          place_id,
          review_id,
          image_id,
          img_seq,
          img_url
        FROM ranked_place_images
        WHERE place_img_rn = 1;
        """, nativeQuery = true)
    List<PlaceImageProjection> findRepresentativeImagesByPlaceIds(@Param("placeIds") List<Long> placeIds);

    interface PlaceImageProjection {
        Long getPlaceId();
        Long getReviewId();
        Long getImageId();
        Short getImgSeq();
        String getImgUrl();
    }
}
