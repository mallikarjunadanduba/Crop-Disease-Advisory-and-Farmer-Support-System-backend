-- Crop Disease Advisory and Farmer Support System Database Setup
-- PostgreSQL Database Creation Script

-- Create database (run this as superuser)
-- CREATE DATABASE cdafss_db;
-- \c cdafss_db;

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    mobile_number VARCHAR(15) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('FARMER', 'EXPERT', 'ADMIN')),
    is_active BOOLEAN NOT NULL DEFAULT true,
    is_approved BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP,
    address TEXT,
    state VARCHAR(100),
    district VARCHAR(100),
    pincode VARCHAR(10)
);

-- Create crops table
CREATE TABLE IF NOT EXISTS crops (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    scientific_name VARCHAR(100),
    family VARCHAR(100),
    growing_season VARCHAR(100),
    climate_requirements TEXT,
    soil_requirements TEXT,
    water_requirements TEXT,
    harvesting_period VARCHAR(100),
    yield_per_hectare VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create diseases table
CREATE TABLE IF NOT EXISTS diseases (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    scientific_name VARCHAR(100),
    symptoms TEXT,
    causes TEXT,
    prevention TEXT,
    treatment TEXT,
    fertilizer_suggestions TEXT,
    pesticide_suggestions TEXT,
    severity_level VARCHAR(100),
    affected_stage VARCHAR(100),
    additional_notes TEXT,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    crop_id BIGINT REFERENCES crops(id) ON DELETE CASCADE
);

-- Create queries table
CREATE TABLE IF NOT EXISTS queries (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    image_url VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')),
    priority VARCHAR(20) DEFAULT 'MEDIUM',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP,
    farmer_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    expert_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    crop_id BIGINT REFERENCES crops(id) ON DELETE SET NULL,
    disease_id BIGINT REFERENCES diseases(id) ON DELETE SET NULL
);

-- Create query_responses table
CREATE TABLE IF NOT EXISTS query_responses (
    id BIGSERIAL PRIMARY KEY,
    content TEXT NOT NULL,
    image_url VARCHAR(500),
    is_solution BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    query_id BIGINT NOT NULL REFERENCES queries(id) ON DELETE CASCADE,
    expert_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE
);

-- Create government_schemes table
CREATE TABLE IF NOT EXISTS government_schemes (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    eligibility_criteria TEXT,
    benefits TEXT,
    application_process TEXT,
    official_website VARCHAR(500),
    contact_info VARCHAR(500),
    start_date DATE,
    end_date DATE,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE
);

-- Create notifications table
CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(30) NOT NULL CHECK (type IN ('DISEASE_ALERT', 'WEATHER_ALERT', 'SCHEME_UPDATE', 'QUERY_RESPONSE', 'SYSTEM_UPDATE')),
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    is_read BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE
);

-- Create discussion_posts table
CREATE TABLE IF NOT EXISTS discussion_posts (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    image_url VARCHAR(500),
    category VARCHAR(30) NOT NULL CHECK (category IN ('GENERAL', 'CROP_DISEASE', 'FARMING_TIPS', 'MARKET_UPDATES', 'WEATHER', 'EQUIPMENT', 'SUCCESS_STORIES')),
    is_approved BOOLEAN NOT NULL DEFAULT false,
    is_pinned BOOLEAN NOT NULL DEFAULT false,
    view_count INTEGER NOT NULL DEFAULT 0,
    like_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    author_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    crop_id BIGINT REFERENCES crops(id) ON DELETE SET NULL
);

-- Create discussion_comments table
CREATE TABLE IF NOT EXISTS discussion_comments (
    id BIGSERIAL PRIMARY KEY,
    content TEXT NOT NULL,
    is_approved BOOLEAN NOT NULL DEFAULT true,
    like_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    post_id BIGINT NOT NULL REFERENCES discussion_posts(id) ON DELETE CASCADE,
    author_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    parent_comment_id BIGINT REFERENCES discussion_comments(id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
CREATE INDEX IF NOT EXISTS idx_users_is_approved ON users(is_approved);

CREATE INDEX IF NOT EXISTS idx_crops_name ON crops(name);
CREATE INDEX IF NOT EXISTS idx_crops_family ON crops(family);
CREATE INDEX IF NOT EXISTS idx_crops_growing_season ON crops(growing_season);

CREATE INDEX IF NOT EXISTS idx_diseases_crop_id ON diseases(crop_id);
CREATE INDEX IF NOT EXISTS idx_diseases_name ON diseases(name);
CREATE INDEX IF NOT EXISTS idx_diseases_severity ON diseases(severity_level);

CREATE INDEX IF NOT EXISTS idx_queries_farmer_id ON queries(farmer_id);
CREATE INDEX IF NOT EXISTS idx_queries_expert_id ON queries(expert_id);
CREATE INDEX IF NOT EXISTS idx_queries_status ON queries(status);
CREATE INDEX IF NOT EXISTS idx_queries_crop_id ON queries(crop_id);

CREATE INDEX IF NOT EXISTS idx_query_responses_query_id ON query_responses(query_id);
CREATE INDEX IF NOT EXISTS idx_query_responses_expert_id ON query_responses(expert_id);

CREATE INDEX IF NOT EXISTS idx_government_schemes_is_active ON government_schemes(is_active);
CREATE INDEX IF NOT EXISTS idx_government_schemes_created_by ON government_schemes(created_by);

CREATE INDEX IF NOT EXISTS idx_notifications_user_id ON notifications(user_id);
CREATE INDEX IF NOT EXISTS idx_notifications_is_read ON notifications(is_read);
CREATE INDEX IF NOT EXISTS idx_notifications_type ON notifications(type);

CREATE INDEX IF NOT EXISTS idx_discussion_posts_author_id ON discussion_posts(author_id);
CREATE INDEX IF NOT EXISTS idx_discussion_posts_category ON discussion_posts(category);
CREATE INDEX IF NOT EXISTS idx_discussion_posts_is_approved ON discussion_posts(is_approved);

CREATE INDEX IF NOT EXISTS idx_discussion_comments_post_id ON discussion_comments(post_id);
CREATE INDEX IF NOT EXISTS idx_discussion_comments_author_id ON discussion_comments(author_id);

-- Insert sample data

-- Insert sample crops
INSERT INTO crops (name, description, scientific_name, family, growing_season, climate_requirements, soil_requirements, water_requirements, harvesting_period, yield_per_hectare) VALUES
('Rice', 'Staple food crop grown in flooded fields', 'Oryza sativa', 'Poaceae', 'Kharif, Rabi', 'Tropical and subtropical climate', 'Clayey soil with good water retention', 'High water requirement', '120-150 days', '4-6 tons per hectare'),
('Wheat', 'Major cereal crop for bread and other products', 'Triticum aestivum', 'Poaceae', 'Rabi', 'Cool and dry climate', 'Well-drained loamy soil', 'Moderate water requirement', '100-120 days', '3-5 tons per hectare'),
('Maize', 'Versatile crop used for food and feed', 'Zea mays', 'Poaceae', 'Kharif', 'Warm climate with adequate rainfall', 'Well-drained fertile soil', 'Moderate water requirement', '80-100 days', '5-8 tons per hectare'),
('Cotton', 'Fiber crop for textile industry', 'Gossypium hirsutum', 'Malvaceae', 'Kharif', 'Warm and dry climate', 'Black cotton soil', 'Moderate water requirement', '150-180 days', '2-4 bales per hectare'),
('Sugarcane', 'Cash crop for sugar production', 'Saccharum officinarum', 'Poaceae', 'Year-round', 'Tropical and subtropical climate', 'Deep, well-drained soil', 'High water requirement', '12-18 months', '80-120 tons per hectare');

-- Insert sample diseases
INSERT INTO diseases (name, scientific_name, symptoms, causes, prevention, treatment, fertilizer_suggestions, pesticide_suggestions, severity_level, affected_stage, additional_notes, crop_id) VALUES
('Brown Spot', 'Cochliobolus miyabeanus', 'Small brown spots on leaves, yellowing, reduced yield', 'Fungal infection, high humidity, poor drainage', 'Proper drainage, crop rotation, resistant varieties', 'Fungicide application, proper irrigation', 'Balanced NPK fertilizer', 'Mancozeb, Propiconazole', 'MEDIUM', 'Vegetative', 'Common in rice during monsoon season', 1),
('Rust', 'Puccinia graminis', 'Orange-yellow pustules on leaves and stems', 'Fungal infection, high humidity, temperature 15-25°C', 'Resistant varieties, proper spacing', 'Fungicide spray, sulfur dusting', 'Low nitrogen, high potassium', 'Tebuconazole, Propiconazole', 'HIGH', 'Flowering', 'Can cause significant yield loss', 2),
('Downy Mildew', 'Peronosclerospora sorghi', 'Yellow streaks on leaves, white downy growth', 'Fungal infection, high humidity, cool temperatures', 'Good drainage, resistant varieties', 'Metalaxyl, Mancozeb', 'Balanced nutrition', 'Metalaxyl, Copper oxychloride', 'HIGH', 'Early vegetative', 'Common in maize during rainy season', 3),
('Boll Rot', 'Fusarium oxysporum', 'Bolls turn brown and rot, premature opening', 'Fungal infection, high humidity, poor air circulation', 'Proper spacing, good drainage', 'Fungicide application', 'Avoid excess nitrogen', 'Carbendazim, Thiophanate-methyl', 'MEDIUM', 'Fruiting', 'Affects cotton quality and yield', 4),
('Red Rot', 'Colletotrichum falcatum', 'Red lesions on stalks, wilting, stunted growth', 'Fungal infection, waterlogging, poor drainage', 'Good drainage, healthy seed', 'Fungicide treatment', 'Balanced NPK', 'Carbendazim, Mancozeb', 'HIGH', 'Vegetative', 'Major disease of sugarcane', 5);

-- Insert sample government schemes
INSERT INTO government_schemes (name, description, eligibility_criteria, benefits, application_process, official_website, contact_info, start_date, end_date, created_by) VALUES
('PM-KISAN', 'Direct income support to farmers', 'Small and marginal farmers with landholding up to 2 hectares', 'Rs. 6000 per year in three installments', 'Online application through PM-KISAN portal', 'https://pmkisan.gov.in', '1800-180-1551', '2019-02-01', '2024-03-31', 1),
('Soil Health Card Scheme', 'Soil testing and nutrient management', 'All farmers across India', 'Free soil testing, personalized recommendations', 'Apply at nearest soil testing laboratory', 'https://soilhealth.dac.gov.in', '011-2338-0000', '2015-02-19', '2025-03-31', 1),
('Pradhan Mantri Fasal Bima Yojana', 'Crop insurance scheme', 'All farmers growing notified crops', 'Premium subsidy, quick claim settlement', 'Online application through insurance company', 'https://pmfby.gov.in', '1800-180-1551', '2016-01-01', '2025-03-31', 1);

-- Create a function to update the updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers to automatically update the updated_at column
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_crops_updated_at BEFORE UPDATE ON crops FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_diseases_updated_at BEFORE UPDATE ON diseases FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_queries_updated_at BEFORE UPDATE ON queries FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_query_responses_updated_at BEFORE UPDATE ON query_responses FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_government_schemes_updated_at BEFORE UPDATE ON government_schemes FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_discussion_posts_updated_at BEFORE UPDATE ON discussion_posts FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_discussion_comments_updated_at BEFORE UPDATE ON discussion_comments FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Grant necessary permissions (adjust as needed for your setup)
-- GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO your_app_user;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO your_app_user;
