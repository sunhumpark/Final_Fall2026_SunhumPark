CREATE DATABASE IF NOT EXISTS vehicle\_service\_db;



USE vehicle\_service\_db;



CREATE TABLE IF NOT EXISTS service\_booking (

&#x20;   booking\_id INT AUTO\_INCREMENT PRIMARY KEY,

&#x20;   customer\_id VARCHAR(20) NOT NULL,

&#x20;   customer\_name VARCHAR(100) NOT NULL,

&#x20;   phone\_number VARCHAR(20) NOT NULL,

&#x20;   vehicle\_registration VARCHAR(20) NOT NULL,

&#x20;   vehicle\_model VARCHAR(100) NOT NULL,

&#x20;   service\_type VARCHAR(50) NOT NULL,

&#x20;   appointment\_date DATE NOT NULL,

&#x20;   appointment\_time VARCHAR(10) NOT NULL

);

