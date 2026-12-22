const express = require('express');
const router = express.Router();
const learningController = require('../controllers/learningController');

// ✅ بررسی کنید که همه این توابع در learningController.js وجود دارند
router.get('/path', learningController.getLearningPath);
router.post('/complete-step', learningController.completeStep);
router.post('/lose-heart', learningController.loseHeart); // این خط باعث خطا شده بود
router.get('/quiz', learningController.generateQuiz);
router.get('/review/:pathId', learningController.getReviewData);
router.get('/reading-quiz/:pathId', learningController.getReadingQuiz);

module.exports = router;