-- 1. add support for ltree in Postgres
CREATE EXTENSION IF NOT EXISTS ltree;

-- 2. verify if the ltree extension was added to the database
SELECT *
FROM pg_extension
WHERE extname = 'ltree';

-- 3. add GIST index on Skill table on column -> path
CREATE INDEX gist_index_path ON skills2 USING GIST (path);

-- 4. create index on user_skill user2_id and skills2_id
CREATE INDEX idx_user_skill_user_id ON user_skill(user2_id);
CREATE INDEX idx_user_skill_skill_id ON user_skill(skills2_id);

-- 4. populate database
INSERT INTO user2 (id, first_name, last_name, ready_to_work)
VALUES ('019b3dbe-8915-76fe-826b-4a98fdaf17dc', 'gigel', 'barosanu', true),
       ('019b3dbe-f650-7799-84c2-a70307d6ac5c', 'fane', 'babanu', true),
       ('019b3dbf-1307-7a1d-84d9-e8f17cfc77c1', 'gica', 'petrescu', false),
       ('019b3dbf-31b5-7ac3-a15c-b946dcbb8a90', 'faraonu', 'ginitoru', false);


INSERT INTO skills2 (id, path, skill_name)
VALUES ('019b3dc0-f538-7b3a-8c1a-ad9548af7a04', 'software.backend.java', 'java'),
       ('019b3dc2-e615-7905-89ee-bd1ed70b1dfd', 'software.backend.python', 'python'),
       ('019b3dc3-1c2c-7b19-8d81-3a8596c9a285', 'software.backend.c_plus_plus', 'c++'),
       ('019b3dc3-35a4-7930-aac9-42b86092d98f', 'software.frontend.javascrypt', 'javascrypt'),
       ('019b3dc3-58d9-77d6-ad1f-5ad38f677980', 'software.frontend.typescript', 'typescript'),
       ('019b3dc3-814a-793e-ae6a-f2b859b125ff', 'software.frontend.html', 'html'),
       ('019b3dc3-9c8f-788f-8ede-c5999dfbbe44', 'software.frontend.css', 'css'),
       ('019b3dc3-b7b0-77b7-869e-15e29f2cd2d1', 'cloud.aws.aws', 'aws'),
       ('019b3dc3-d322-7dd0-a607-985680c6428c', 'cloud.aws.aws_s3', 'aws s3'),
       ('019b3dc3-f355-75c5-8b23-d17aae28b95a', 'cloud.aws.aws_sns', 'aws sns'),
       ('019b3dc4-0ce4-773b-88cf-0cfcf414cf76', 'cloud.aws.aws_lamba', 'aws lambda'),
       ('019b3dc4-242c-7cff-91de-3a25e96d33b6', 'cloud.gcp.cgp_compute', 'gcp compute'),
       ('019b3dc4-514c-745f-80c5-ba1f9fb23513', 'cloud.gcp.gcp_gke', 'gcp hke'),
       ('019b3dc4-683c-7aaa-bb0d-abd789c5f1fc', 'cloud.gcp.firestore', 'gcp firestore'),
       ('019b3dc4-8442-7692-bd03-8c419ffa4a5a', 'cloud.gcp.vertex_ai', 'gcp vertex ai'),
       ('019b3dc4-9d31-7d19-b15b-2b139127acce', 'ai.gen_ai.llm', 'llm'),
       ('019b3dca-89e1-74ad-ba11-42cde7ecb217', 'ai.gen_ai.rag', 'rag'),
       ('019b3dca-c496-71b1-9275-df0ddb9782e4', 'ai.deep.learning.pytorch', 'pytorch'),
       ('019b3dca-feeb-7a00-a3d9-cd2bc3eb89a9', 'ai.deep.learning.tensorflow', 'tensorflow'),
       ('019b3dcb-17ef-7c44-ad3d-c1b3343bded3', 'ai.machine_learning.python', 'python'),
       ('019b3dcb-2cdd-73e3-9c5a-fcaed4543e61', 'ai.machine_learning.random_forest', 'random forest'),
       ('019b3dcb-3ffb-7c91-976d-267bf8ddefd4', 'ai.machine_learning', 'java'),
       ('019b3dcb-56d1-7e92-a9da-1e46f03a2d4d', 'ai.computer_vision.stable_diffusion', 'stable diffusion'),
       ('019b3dcb-6b5b-7344-a70a-b4c8a2c72fa6', 'ai.computer_vision.yolo', 'yolo'),
       ('019b3dcb-7d9e-7b4f-b3e6-69a778047c94', 'cloud.azure.azure', 'azure'),
       ('019b3dcb-942a-7803-8767-484426619a1c', 'cloud.azure.functions', 'functions'),
       ('019b4167-14df-70a3-972b-11ba17b3db48', 'cloud.azure.aks', 'aks'),
       ('019b4aa9-85f5-7248-b96d-e436d6c9e1ea', 'cloud.gcp', 'gcp AI');


INSERT INTO address2 (id, street, user2_id)
VALUES ('019b415c-6038-7411-8916-0961b68ef2ad', 'street1', '019b3dbe-8915-76fe-826b-4a98fdaf17dc'),
       ('019b415c-880f-7b25-912e-731a429afb9c', 'street12', '019b3dbe-8915-76fe-826b-4a98fdaf17dc'),
       ('019b415c-97ba-7e3a-ad20-7a5a21ab45a6', 'street3', '019b3dbf-31b5-7ac3-a15c-b946dcbb8a90'),
       ('019b415c-a5d7-7a18-83dc-2ccaeb90e229', 'stree41', '019b3dbf-31b5-7ac3-a15c-b946dcbb8a90'),
       ('019b415c-b2da-7cb1-aaf8-38a62891146e', 'street5', '019b3dbf-31b5-7ac3-a15c-b946dcbb8a90'),
       ('019b415c-c330-7479-b448-07efee4d1f17', 'street6', '019b3dbf-1307-7a1d-84d9-e8f17cfc77c1'),
       ('019b415c-d231-7ae6-9389-be5b1a7bd966', 'street7', '019b3dbf-1307-7a1d-84d9-e8f17cfc77c1'),
       ('019b415c-e982-7c27-ae1d-7b686a2f6e3e', 'street8', '019b3dbe-f650-7799-84c2-a70307d6ac5c');

INSERT INTO user_skill (id, level, user2_id, skills2_id)
VALUES
-- GIGEL (019b3dbe-8915-76fe-826b-4a98fdaf17dc) - 10 Skills
('0193eb7a-5b01-7ec3-8000-47b489a7f1a2', '4', '019b3dbe-8915-76fe-826b-4a98fdaf17dc', '019b3dc3-b7b0-77b7-869e-15e29f2cd2d1'), -- aws
('0193eb7a-5b02-74c9-8000-881c15f9d453', '3', '019b3dbe-8915-76fe-826b-4a98fdaf17dc', '019b3dc0-f538-7b3a-8c1a-ad9548af7a04'), -- java (backend)
('0193eb7a-5b03-7da5-8000-c9a3d42b9e14', '2', '019b3dbe-8915-76fe-826b-4a98fdaf17dc', '019b3dc4-9d31-7d19-b15b-2b139127acce'), -- llm (ai)
('0193eb7a-5b04-7182-8000-d29a5f6e8b25', '1', '019b3dbe-8915-76fe-826b-4a98fdaf17dc', '019b3dc3-d322-7dd0-a607-985680c6428c'), -- aws s3
('0193eb7a-5b05-79e1-8000-e1b2c3d4e5f6', '4', '019b3dbe-8915-76fe-826b-4a98fdaf17dc', '019b3dca-89e1-74ad-ba11-42cde7ecb217'), -- rag (ai)
('0193eb7a-5b06-72fa-8000-f1c2d3b4a5e6', '3', '019b3dbe-8915-76fe-826b-4a98fdaf17dc', '019b3dc3-814a-793e-ae6a-f2b859b125ff'), -- html
('0193eb7a-5b07-7bc4-8000-a1b2c3d4e5f7', '2', '019b3dbe-8915-76fe-826b-4a98fdaf17dc', '019b3dc3-9c8f-788f-8ede-c5999dfbbe44'), -- css
('0193eb7a-5b08-75d1-8000-b2c3d4e5f6a7', '1', '019b3dbe-8915-76fe-826b-4a98fdaf17dc', '019b3dc4-0ce4-773b-88cf-0cfcf414cf76'), -- aws lambda
('0193eb7a-5b09-7a02-8000-c3d4e5f6a7b8', '2', '019b3dbe-8915-76fe-826b-4a98fdaf17dc', '019b3dc3-58d9-77d6-ad1f-5ad38f677980'), -- typescript
('0193eb7a-5b0a-7e11-8000-d4e5f6a7b8c9', '3', '019b3dbe-8915-76fe-826b-4a98fdaf17dc', '019b3dc2-e615-7905-89ee-bd1ed70b1dfd'), -- python (backend)

-- FARAONU (019b3dbf-31b5-7ac3-a15c-b946dcbb8a90) - 4 Specific Skills
('0193eb7a-5b0b-712c-8000-e5f6a7b8c9d0', '4', '019b3dbf-31b5-7ac3-a15c-b946dcbb8a90', '019b3dcb-7d9e-7b4f-b3e6-69a778047c94'), -- azure
('0193eb7a-5b0c-783a-8000-f6a7b8c9d0e1', '2', '019b3dbf-31b5-7ac3-a15c-b946dcbb8a90', '019b3dcb-942a-7803-8767-484426619a1c'), -- aks (azure cloud)
('0193eb7a-5b0d-74d5-8000-07b8c9d0e1f2', '3', '019b3dbf-31b5-7ac3-a15c-b946dcbb8a90', '019b3dc0-f538-7b3a-8c1a-ad9548af7a04'), -- java
('0193eb7a-5b0e-7c22-8000-18c9d0e1f2a3', '1', '019b3dbf-31b5-7ac3-a15c-b946dcbb8a90', '019b3dca-feeb-7a00-a3d9-cd2bc3eb89a9'), -- tensorflow (ai)

-- GICA (019b3dbf-1307-7a1d-84d9-e8f17cfc77c1)
('0193eb7a-5b0f-7f11-8000-29d0e1f2a3b4', '4', '019b3dbf-1307-7a1d-84d9-e8f17cfc77c1', '019b3dc2-e615-7905-89ee-bd1ed70b1dfd'), -- python (backend)

-- FANE (019b3dbe-f650-7799-84c2-a70307d6ac5c)
('0193eb7a-5b10-756d-8000-3ad1e2f3a4b5', '3', '019b3dbe-f650-7799-84c2-a70307d6ac5c', '019b3dcb-17ef-7c44-ad3d-c1b3343bded3'), -- python (ai)
('019b4aac-1e9f-74e1-9fd0-ee922c7bef22', '4', '019b3dbe-f650-7799-84c2-a70307d6ac5c', '019b4aa9-85f5-7248-b96d-e436d6c9e1ea'); -- gcp