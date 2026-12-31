package com.one.mongo.spring.template;


import com.one.mongo.spring.entity.Comment;
import com.one.mongo.spring.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MongoTemplateService {

    /**
     * Repository 派生查询（最适合简单等值/范围过滤）
     */
    @Autowired
    private CommentRepository commentRepository;

    /**
     * MongoTemplate + Query / Criteria（最适合动态条件、分页、排序）
     */
    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * 保存一个评论
     *
     * @param comment
     */
    public void saveComment(Comment comment) {
        //如果需要自定义主键，可以在这里指定主键；如果不指定主键，MongoDB会自动生成主键
        //设置一些默认初始值。。。
        //调用dao
        commentRepository.save(comment);
    }

    /**
     * 更新评论
     *
     * @param comment
     */
    public void updateComment(Comment comment) {
        //调用dao
        commentRepository.save(comment);
    }

    /**
     * 根据id删除评论
     *
     * @param id
     */
    public void deleteCommentById(String id) {
        //调用dao
        commentRepository.deleteById(id);
    }

    /**
     * 查询所有评论
     */
    public List<Comment> findCommentList() {
        //调用dao
        return commentRepository.findAll();
    }

    /**
     * 根据id查询评论
     *
     * @param id 文档ID
     */
    public Comment findCommentById(String id) {
        //调用dao
        return commentRepository.findById(id).get();
    }

    public Page<Comment> findCommentsByParentId(String parentId, int page, int size) {
        return commentRepository.findCommentsByParentId(parentId, PageRequest.of(page - 1, size));
    }

    /**
     * MongoTemplate + Query / Criteria（最适合动态条件、分页、排序）
     * @param name name
     * @param likenum likenum
     */
    public void queryCommentsByCriteriaAndQuery(String name, Integer likenum) {
        Criteria criteria = Criteria.where("name").is(name)
                .and("likenum").gt(likenum);

        Query query = new Query(criteria)
                .with(Sort.by(Sort.Direction.DESC, "createdAt"))
                .skip(20)
                .limit(10);
        List<Comment> documentList = mongoTemplate.find(query, Comment.class);
        documentList.forEach(System.out::println);
    }

    /**
     * Aggregation 聚合管道（等价 GROUP BY / JOIN / 子查询）
     * @param name name
     * @param likenum likenum
     */
    public void queryCommentsByAggregation(String name, Integer likenum) {
        // 等价于 SELECT status, COUNT(*) AS cnt, SUM(likenum) AS total FROM orders GROUP BY status
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("deleted").is(false)),
                Aggregation.group("status")
                        .count().as("cnt")
                        .sum("likenum").as("total")
        );

        AggregationResults<Document> results = mongoTemplate.aggregate(agg, "orders", Document.class);
        List<Document> documentList = results.getMappedResults();
        documentList.forEach(System.out::println);
    }

    public void updateCommentLikenum(String id) {
        //  查询条件
        Query query = Query.query(Criteria.where("_id").is(id));
        //  更新条件
        Update update = new Update();
        update.inc("likenum");
        mongoTemplate.updateFirst(query, update, Comment.class);
    }
}
