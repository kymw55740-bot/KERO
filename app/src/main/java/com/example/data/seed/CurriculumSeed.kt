package com.example.data.seed

import com.example.data.local.LessonEntity
import com.example.data.local.SentenceEntity

object CurriculumSeed {
    val lessons: List<LessonEntity> = CurriculumSeedPart1.lessons + CurriculumSeedPart2.lessons
    val sentences: List<SentenceEntity> = CurriculumSeedPart1.sentences + CurriculumSeedPart2.sentences
}
