def extended_gcd(a: int, b: int):
    """
    Расширенный алгоритм Евклида для нахождения gcd(a, b) и коэффициентов x, y таких, что ax + by = gcd(a, b).

    Args:
        a: целое число
        b: целое число
    Returns:
        tuple: (gcd, x, y)
    """
    u = (a, 1, 0)
    v = (b, 0, 1)

    while v[0] != 0:
        q = u[0] // v[0]
        t = (u[0] % v[0], u[1] - q * v[1], u[2] - q * v[2])
        u, v = v, t
    return u  # (gcd, x, y)
