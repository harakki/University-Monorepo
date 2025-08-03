package com.harakki.uni.ssw.recommendation.service.repository;

import com.harakki.uni.ssw.recommendation.service.model.Species;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpeciesRepository extends Neo4jRepository<Species, String> {
}
