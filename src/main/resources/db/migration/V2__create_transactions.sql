CREATE TABLE tb_transactions (
                              id UUID PRIMARY KEY,
                              description VARCHAR(255) NOT NULL,
                              amount NUMERIC(19, 2) NOT NULL,
                              type VARCHAR(20) NOT NULL,
                              transaction_date DATE NOT NULL,
                              notes VARCHAR(500),
                              category_id UUID NOT NULL,
                              created_at TIMESTAMP NOT NULL,
                              updated_at TIMESTAMP NOT NULL,

                              CONSTRAINT fk_transaction_category
                                  FOREIGN KEY (category_id)
                                      REFERENCES tb_categories(id),

                              CONSTRAINT chk_transaction_amount
                                  CHECK (amount > 0)
);