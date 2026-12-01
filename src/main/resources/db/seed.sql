-- =====================================================================
-- Synthetic starter data (no real people). Loaded once, only when the
-- database is empty. User accounts are NOT seeded here, because the
-- password hash format belongs to the authentication code.
-- =====================================================================

-- Skills (1 = beginner ... 5 = expert is used everywhere)
INSERT INTO skills (skill_id, name, category) VALUES
 (1,  'Java',                      'Technical'),
 (2,  'Python',                    'Technical'),
 (3,  'SQL',                       'Technical'),
 (4,  'Web Development',           'Technical'),
 (5,  'Data Analysis',             'Technical'),
 (6,  'Machine Learning',          'Technical'),
 (7,  'Networking',                'Technical'),
 (8,  'Cyber Security',            'Technical'),
 (9,  'UI/UX Design',              'Creative'),
 (10, 'Statistics',                'Analytical'),
 (11, 'Problem Solving',           'Analytical'),
 (12, 'Communication',             'Interpersonal'),
 (13, 'Teamwork',                  'Interpersonal'),
 (14, 'Project Management',        'Management'),
 (15, 'Cloud Computing',           'Technical'),
 (16, 'Business Analysis',         'Management');

INSERT INTO qualifications (qualification_id, name) VALUES
 (1, 'A-Levels'),
 (2, 'BSc Computer Science'),
 (3, 'BSc Mathematics'),
 (4, 'BSc Business Management'),
 (5, 'CompTIA Security+'),
 (6, 'AWS Cloud Practitioner'),
 (7, 'PRINCE2 Foundation');

INSERT INTO interests (interest_id, name) VALUES
 (1, 'Programming'),
 (2, 'Data'),
 (3, 'Artificial Intelligence'),
 (4, 'Security'),
 (5, 'Design'),
 (6, 'Business'),
 (7, 'Leadership'),
 (8, 'Infrastructure');

-- Career profiles
INSERT INTO careers (career_id, title, description, sector) VALUES
 (1, 'Software Developer',     'Designs, builds and maintains software applications.',                 'Technology'),
 (2, 'Data Analyst',           'Turns raw data into reports and insights that support decisions.',     'Technology'),
 (3, 'Data Scientist',         'Builds statistical and machine-learning models to make predictions.',  'Technology'),
 (4, 'Cyber Security Analyst', 'Monitors and protects systems and networks against attacks.',          'Security'),
 (5, 'UX Designer',            'Researches users and designs usable, accessible interfaces.',          'Creative'),
 (6, 'Network Engineer',       'Plans, builds and supports an organisation''s networks.',              'Infrastructure'),
 (7, 'IT Project Manager',     'Plans and leads technology projects to deliver on time and budget.',   'Management'),
 (8, 'Cloud Engineer',         'Builds and runs applications on cloud platforms such as AWS or Azure.', 'Technology'),
 (9, 'Business Analyst',       'Bridges business needs and technical teams by defining requirements.', 'Business');

-- Required skills and levels for each career
INSERT INTO career_skills (career_id, skill_id, required_level) VALUES
 (1, 1, 4), (1, 3, 3), (1, 11, 4), (1, 13, 3), (1, 4, 2),
 (2, 3, 4), (2, 5, 4), (2, 10, 3), (2, 12, 3), (2, 2, 2),
 (3, 2, 4), (3, 6, 4), (3, 10, 4), (3, 5, 4), (3, 3, 3),
 (4, 8, 4), (4, 7, 3), (4, 11, 4), (4, 12, 3),
 (5, 9, 4), (5, 12, 4), (5, 4, 2), (5, 13, 3),
 (6, 7, 4), (6, 8, 3), (6, 11, 3), (6, 15, 2),
 (7, 14, 4), (7, 12, 4), (7, 13, 4), (7, 16, 3),
 (8, 15, 4), (8, 7, 3), (8, 2, 3), (8, 8, 2),
 (9, 16, 4), (9, 12, 4), (9, 5, 3), (9, 3, 2);

INSERT INTO career_qualifications (career_id, qualification_id) VALUES
 (1, 2), (2, 2), (2, 3), (3, 3), (3, 2), (4, 5), (4, 2),
 (6, 2), (7, 7), (7, 4), (8, 6), (8, 2), (9, 4);

INSERT INTO career_interests (career_id, interest_id) VALUES
 (1, 1), (2, 2), (3, 2), (3, 3), (4, 4), (5, 5), (6, 8),
 (7, 7), (7, 6), (8, 8), (8, 1), (9, 6), (9, 2);

-- Learning resources and the skills they help with
INSERT INTO learning_resources (resource_id, title, description, resource_type) VALUES
 (1,  'Java Programming Fundamentals',  'Object-oriented Java from the basics to collections.',        'Course'),
 (2,  'Python for Everybody',           'Introductory Python programming and data handling.',          'Course'),
 (3,  'SQL Practice Lab',               'Interactive SQL exercises from SELECT to joins.',             'Course'),
 (4,  'Responsive Web Design',          'HTML, CSS and accessible page layout.',                       'Course'),
 (5,  'Intro to Data Analysis',         'Cleaning, exploring and visualising data sets.',              'Course'),
 (6,  'Machine Learning Crash Course',  'Core ML concepts with hands-on exercises.',                   'Course'),
 (7,  'Networking Essentials',          'TCP/IP, routing, switching and subnetting.',                  'Course'),
 (8,  'Security Fundamentals',          'Threats, controls and incident response basics.',             'Course'),
 (9,  'Design Thinking Workshop',       'User research, wireframing and usability testing.',           'Workshop'),
 (10, 'Statistics and Probability',     'Descriptive statistics, distributions and inference.',        'Course'),
 (11, 'University Careers Workshop: Presenting with Confidence', 'Communication and presentation skills.', 'Workshop'),
 (12, 'Agile Project Management',       'Scrum, Kanban and planning techniques.',                      'Course'),
 (13, 'Cloud Computing Basics',         'Core cloud services, pricing and deployment.',                'Course'),
 (14, 'Business Analysis Fundamentals', 'Requirements gathering and process modelling.',               'Course'),
 (15, 'Team Project Skills',            'Collaboration, version control and working in a team.',       'Workshop');

INSERT INTO resource_links (resource_id, url) VALUES
 (1,  'https://dev.java/learn/'),
 (2,  'https://www.py4e.com/'),
 (3,  'https://sqlbolt.com/'),
 (4,  'https://www.freecodecamp.org/learn/'),
 (5,  'https://www.khanacademy.org/math/statistics-probability'),
 (6,  'https://developers.google.com/machine-learning/crash-course'),
 (7,  'https://www.netacad.com/'),
 (8,  'https://www.ncsc.gov.uk/'),
 (9,  'https://www.interaction-design.org/'),
 (10, 'https://www.khanacademy.org/math/statistics-probability'),
 (12, 'https://www.atlassian.com/agile'),
 (13, 'https://aws.amazon.com/training/'),
 (14, 'https://www.iiba.org/'),
 (15, 'https://docs.github.com/en/get-started');

INSERT INTO resource_skills (resource_id, skill_id) VALUES
 (1, 1), (1, 11),
 (2, 2),
 (3, 3),
 (4, 4),
 (5, 5), (5, 10),
 (6, 6), (6, 2),
 (7, 7),
 (8, 8),
 (9, 9),
 (10, 10),
 (11, 12),
 (12, 14), (12, 13),
 (13, 15),
 (14, 16),
 (15, 13), (15, 12);
