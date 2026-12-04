CREATE DATABASE IF NOT EXISTS fincore_auth;
CREATE DATABASE IF NOT EXISTS fincore_user;
CREATE DATABASE IF NOT EXISTS fincore_account;
CREATE DATABASE IF NOT EXISTS fincore_payment;
CREATE DATABASE IF NOT EXISTS fincore_ledger;
CREATE DATABASE IF NOT EXISTS fincore_fraud;
CREATE DATABASE IF NOT EXISTS fincore_notification;

GRANT ALL PRIVILEGES ON fincore_auth.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON fincore_user.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON fincore_account.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON fincore_payment.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON fincore_ledger.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON fincore_fraud.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON fincore_notification.* TO 'root'@'%';
FLUSH PRIVILEGES;