package com.codemon.sulrail.feature.mate.persistence;

import com.codemon.sulrail.feature.mate.domain.Bookmark;
import com.codemon.sulrail.feature.mate.domain.BookmarkId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, BookmarkId> {
}
