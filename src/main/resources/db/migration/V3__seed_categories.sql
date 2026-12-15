INSERT INTO tb_categories (id, name, description, created_at)
VALUES
    (
        gen_random_uuid(),
        'Alimentação',
        'Despesas com restaurantes, supermercados e refeições.',
        CURRENT_TIMESTAMP
    ),
    (
        gen_random_uuid(),
        'Moradia',
        'Despesas com aluguel, contas domésticas e manutenção.',
        CURRENT_TIMESTAMP
    ),
    (
        gen_random_uuid(),
        'Transporte',
        'Despesas com combustível, transporte público e manutenção veicular.',
        CURRENT_TIMESTAMP
    ),
    (
        gen_random_uuid(),
        'Salário',
        'Receitas provenientes de salários e remunerações profissionais.',
        CURRENT_TIMESTAMP
    ),
    (
        gen_random_uuid(),
        'Investimentos',
        'Receitas provenientes de rendimentos e retornos de investimentos.',
        CURRENT_TIMESTAMP
    );