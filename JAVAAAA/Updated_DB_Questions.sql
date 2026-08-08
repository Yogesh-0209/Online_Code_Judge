-- ══════════════════════════════════════════════════════════
-- Online Code Judge — Updated Questions Seed
-- Run this in MySQL Workbench or any MySQL client
-- This REPLACES old questions with 3 LeetCode problems
-- LeetCode #1, #26, #27 — 5 test cases each (with edge cases)
-- ══════════════════════════════════════════════════════════

USE online_judge;

-- ─── STEP 1: Clear old data (order matters due to foreign keys) ───
DELETE FROM test_cases;
DELETE FROM submissions;
DELETE FROM questions;

-- Reset auto_increment so IDs start from 1 again
ALTER TABLE test_cases   AUTO_INCREMENT = 1;
ALTER TABLE submissions  AUTO_INCREMENT = 1;
ALTER TABLE questions    AUTO_INCREMENT = 1;

-- ══════════════════════════════════════════════════════════
-- QUESTION 1: Two Sum (LeetCode #1)
-- ══════════════════════════════════════════════════════════
INSERT INTO questions (title, description, difficulty) VALUES (
    'Two Sum',
    'Given an array of n integers and a target value, find TWO numbers that add up to the target.\nReturn their 0-based indices separated by a space. Smaller index comes first.\n\n──── INPUT FORMAT ────\nLine 1: n (size of array)\nLine 2: n space-separated integers\nLine 3: target value\n\n──── OUTPUT FORMAT ────\nTwo indices separated by a single space\n\n──── EXAMPLE ────\nInput:\n4\n2 7 11 15\n9\n\nOutput:\n0 1\n\nExplanation: nums[0] + nums[1] = 2 + 7 = 9\n\nNote: Exactly one valid answer always exists.',
    'Easy'
);

-- Test cases for Two Sum (question_id = 1)
INSERT INTO test_cases (question_id, input, expected_output, is_sample) VALUES

-- TC1: Basic case — answer at the beginning
(1, '4\n2 7 11 15\n9',   '0 1',  TRUE),

-- TC2: Answer not at start
(1, '3\n3 2 4\n6',       '1 2',  TRUE),

-- TC3: Edge — both values are the same (duplicates in array)
(1, '2\n3 3\n6',         '0 1',  FALSE),

-- TC4: Edge — larger array, answer in middle
(1, '5\n1 5 3 2 4\n4',   '0 2',  FALSE),

-- TC5: Edge — zeros in array
(1, '4\n0 4 3 0\n0',     '0 3',  FALSE);


-- ══════════════════════════════════════════════════════════
-- QUESTION 2: Remove Duplicates from Sorted Array (LeetCode #26)
-- ══════════════════════════════════════════════════════════
INSERT INTO questions (title, description, difficulty) VALUES (
    'Remove Duplicates from Sorted Array',
    'Given a SORTED array, remove duplicates in-place so each unique element appears only once.\nReturn k (count of unique elements) on Line 1.\nPrint the first k unique elements on Line 2.\n\n──── INPUT FORMAT ────\nLine 1: n (size of array)\nLine 2: n space-separated sorted integers\n\n──── OUTPUT FORMAT ────\nLine 1: k (number of unique elements)\nLine 2: first k elements separated by space\n(If k = 0, print only 0 — no second line)\n\n──── EXAMPLE ────\nInput:\n3\n1 1 2\n\nOutput:\n2\n1 2\n\nExplanation: After removing duplicate 1, we have [1, 2], k = 2',
    'Easy'
);

-- Test cases for Remove Duplicates (question_id = 2)
INSERT INTO test_cases (question_id, input, expected_output, is_sample) VALUES

-- TC1: Basic — one duplicate pair
(2, '3\n1 1 2',                 '2\n1 2',        TRUE),

-- TC2: Multiple duplicates mixed
(2, '10\n0 0 1 1 1 2 2 3 3 4', '5\n0 1 2 3 4',  TRUE),

-- TC3: Edge — single element (nothing to remove)
(2, '1\n1',                     '1\n1',           FALSE),

-- TC4: Edge — ALL elements are same
(2, '4\n1 1 1 1',               '1\n1',           FALSE),

-- TC5: Edge — NO duplicates at all
(2, '5\n1 2 3 4 5',             '5\n1 2 3 4 5',  FALSE);


-- ══════════════════════════════════════════════════════════
-- QUESTION 3: Remove Element (LeetCode #27)
-- ══════════════════════════════════════════════════════════
INSERT INTO questions (title, description, difficulty) VALUES (
    'Remove Element',
    'Given an array and a value val, remove ALL occurrences of val in-place.\nReturn k (count of remaining elements) on Line 1.\nPrint the remaining elements in their original order on Line 2.\n\n──── INPUT FORMAT ────\nLine 1: n (size of array)\nLine 2: n space-separated integers\nLine 3: val (the value to remove)\n\n──── OUTPUT FORMAT ────\nLine 1: k (count of elements not equal to val)\nLine 2: the remaining k elements in order (if k > 0)\n(If k = 0, print only 0 — no second line)\n\n──── EXAMPLE ────\nInput:\n4\n3 2 2 3\n3\n\nOutput:\n2\n2 2\n\nExplanation: Remove all 3s, remaining = [2, 2], k = 2',
    'Easy'
);

-- Test cases for Remove Element (question_id = 3)
INSERT INTO test_cases (question_id, input, expected_output, is_sample) VALUES

-- TC1: Basic — val appears at start and end
(3, '4\n3 2 2 3\n3',          '2\n2 2',        TRUE),

-- TC2: Val appears in middle multiple times
(3, '8\n0 1 2 2 3 0 4 2\n2',  '5\n0 1 3 0 4',  TRUE),

-- TC3: Edge — val NOT in array at all
(3, '4\n1 2 3 4\n5',          '4\n1 2 3 4',    FALSE),

-- TC4: Edge — ALL elements equal to val (k becomes 0)
(3, '3\n1 1 1\n1',            '0',             FALSE),

-- TC5: Edge — single element, val is NOT that element
(3, '1\n1\n2',                '1\n1',          FALSE);


-- ══════════════════════════════════════════════════════════
-- VERIFY: Run these SELECT statements to confirm data
-- ══════════════════════════════════════════════════════════

SELECT 'questions table:' AS check_name;
SELECT id, title, difficulty FROM questions;

SELECT 'test_cases count per question:' AS check_name;
SELECT question_id, COUNT(*) AS total_test_cases
FROM test_cases
GROUP BY question_id;

SELECT 'all test cases:' AS check_name;
SELECT id, question_id, LEFT(input, 30) AS input_preview,
       expected_output, is_sample
FROM test_cases
ORDER BY question_id, id;
