import json
from pathlib import Path

from .utils import read_header, detect_file_type


def decrypt_file(input_path, output_path, **kwargs):
    """
    Функция дешифрования файлов.
    
    Args:
        input_path: путь к зашифрованному файлу
        output_path: путь для сохранения расшифрованного файла
        **kwargs: дополнительные параметры (ключи, секреты и т.д.)
            - key: ключ для Vernam без DH
            - private_key: приватный ключ для Vernam с DH или ElGamal
            - d: секретный ключ d для RSA
            - n: модуль n для RSA (опционально, берется из заголовка)
            - x: секретный ключ x для ElGamal (опционально, берется из заголовка)
    
    Returns:
        dict: информация о расшифровке (тип алгоритма, параметры)
    """
    file_type = detect_file_type(input_path)
    
    if file_type is None:
        raise ValueError(f"Не удалось определить тип файла: {input_path}")
    
    # Импортировать модули только при необходимости
    if file_type == 'vernam':
        from .vernam import vernam_decrypt_file
        vernam_decrypt_file(input_path, output_path, 
                          key=kwargs.get('key'),
                          private_key=kwargs.get('private_key'))
        return {'algorithm': 'vernam', 'status': 'success'}
    
    elif file_type == 'rsa':
        from .ciphers import rsa_decrypt_file
        d = kwargs.get('d')
        if d is None:
            raise ValueError("Для расшифровки RSA требуется параметр 'd'")
        rsa_decrypt_file(input_path, output_path, d, kwargs.get('n'))
        return {'algorithm': 'rsa', 'status': 'success'}
    
    elif file_type == 'elgamal':
        from .ciphers import elgamal_decrypt_file
        elgamal_decrypt_file(input_path, output_path, x=kwargs.get('x'))
        return {'algorithm': 'elgamal', 'status': 'success'}
    
    elif file_type == 'shamir':
        from .ciphers import shamir_decrypt_file
        shamir_decrypt_file(input_path, output_path)
        return {'algorithm': 'shamir', 'status': 'success'}
    
    else:
        raise ValueError(f"Неподдерживаемый тип файла: {file_type}")


def verify_signature(filepath, signature_path=None):
    """
    Функция проверки цифровой подписи.
    
    Args:
        filepath: путь к файлу, подпись которого нужно проверить
        signature_path: путь к файлу подписи (если None, ищет <filepath>.sig)
    
    Returns:
        dict: результат проверки {'valid': bool, 'algorithm': str, 'details': dict}
    """
    if signature_path is None:
        # Автоматически найти файл подписи
        sig_path = Path(filepath).with_suffix(Path(filepath).suffix + '.sig')
        if sig_path.exists():
            signature_path = str(sig_path)
        else:
            raise FileNotFoundError(f"Файл подписи не найден: {sig_path}")
    
    # Определить тип подписи
    try:
        with open(signature_path, 'r') as f:
            signature_data = json.load(f)
        
        algorithm = signature_data.get('algorithm')
        if not algorithm:
            raise ValueError("В файле подписи отсутствует поле 'algorithm'")
        
        # Импортировать модули только при необходимости
        if algorithm == 'rsa':
            from .signatures import rsa_verify_signature
            result = rsa_verify_signature(filepath, signature_path)
            return {
                'valid': result,
                'algorithm': 'rsa',
                'details': {
                    'n': signature_data.get('n'),
                    'e': signature_data.get('e'),
                    'hash_algo': signature_data.get('hash_algo')
                }
            }
        
        elif algorithm == 'elgamal':
            from .signatures import elgamal_verify_signature
            result = elgamal_verify_signature(filepath, signature_path)
            return {
                'valid': result,
                'algorithm': 'elgamal',
                'details': {
                    'p': signature_data.get('p'),
                    'g': signature_data.get('g'),
                    'y': signature_data.get('y'),
                    'hash_algo': signature_data.get('hash_algo')
                }
            }
        
        elif algorithm == 'gost':
            from .signatures import gost_verify_signature
            result = gost_verify_signature(filepath, signature_path)
            return {
                'valid': result,
                'algorithm': 'gost',
                'details': {
                    'p': signature_data.get('p'),
                    'q': signature_data.get('q'),
                    'a': signature_data.get('a'),
                    'y': signature_data.get('y'),
                    'hash_algo': signature_data.get('hash_algo')
                }
            }
        
        elif algorithm == 'dsa':
            from .signatures import dsa_verify_signature
            result = dsa_verify_signature(filepath, signature_path)
            return {
                'valid': result,
                'algorithm': 'dsa',
                'details': {
                    'p': signature_data.get('p'),
                    'q': signature_data.get('q'),
                    'g': signature_data.get('g'),
                    'y': signature_data.get('y'),
                    'hash_algo': signature_data.get('hash_algo')
                }
            }
        
        else:
            raise ValueError(f"Неподдерживаемый алгоритм подписи: {algorithm}")
    
    except json.JSONDecodeError:
        raise ValueError(f"Некорректный формат файла подписи: {signature_path}")


def sign_file(filepath, signature_path=None, algorithm='rsa', **kwargs):
    """
    Функция подписи файлов.
    
    Args:
        filepath: путь к файлу для подписи
        signature_path: путь для сохранения подписи (если None, будет <filepath>.sig)
        algorithm: алгоритм подписи ('rsa', 'elgamal', 'gost', 'dsa')
        **kwargs: параметры для конкретного алгоритма (ключи и т.д.)
    
    Returns:
        dict: информация о подписи (путь к файлу, параметры и т.д.)
    """
    if signature_path is None:
        p = Path(filepath)
        signature_path = str(p.with_suffix(p.suffix + '.sig'))
    
    algorithm = algorithm.lower()
    
    if algorithm == 'rsa':
        from .signatures import rsa_sign_file, rsa_generate_keys
        
        # Генерировать ключи если не предоставлены
        if 'd' not in kwargs or 'n' not in kwargs:
            p, q, n, e, d = rsa_generate_keys(kwargs.get('bit_length', 1024))
            kwargs.update({'d': d, 'n': n, 'e': e, 'p': p, 'q': q})
        
        rsa_sign_file(filepath, signature_path, kwargs['d'], kwargs['n'], 
                     kwargs.get('hash_algo', 'sha256'))
        
        return {
            'algorithm': 'rsa',
            'signature_path': signature_path,
            'keys': {
                'n': kwargs['n'],
                'e': kwargs.get('e', 65537),
                'd': kwargs['d']
            }
        }
    
    elif algorithm == 'elgamal':
        from .signatures import elgamal_sign_file, elgamal_generate_keys
        
        if 'x' not in kwargs or 'p' not in kwargs or 'g' not in kwargs:
            p, g, x, y = elgamal_generate_keys(kwargs.get('bit_length', 256))
            kwargs.update({'p': p, 'g': g, 'x': x, 'y': y})
        
        elgamal_sign_file(filepath, signature_path, kwargs['p'], kwargs['g'], kwargs['x'],
                         kwargs.get('hash_algo', 'sha256'))
        
        return {
            'algorithm': 'elgamal',
            'signature_path': signature_path,
            'keys': {
                'p': kwargs['p'],
                'g': kwargs['g'],
                'x': kwargs['x'],
                'y': kwargs.get('y')
            }
        }
    
    elif algorithm == 'gost':
        from .signatures import gost_sign_file, gost_generate_keys
        
        if 'x' not in kwargs:
            p, q, a, x, y = gost_generate_keys(kwargs.get('bit_length', 256))
            kwargs.update({'p': p, 'q': q, 'a': a, 'x': x, 'y': y})
        
        gost_sign_file(filepath, signature_path, kwargs['p'], kwargs['q'], kwargs['a'], kwargs['x'],
                      kwargs.get('hash_algo', 'sha256'))
        
        return {
            'algorithm': 'gost',
            'signature_path': signature_path,
            'keys': {
                'p': kwargs['p'],
                'q': kwargs['q'],
                'a': kwargs['a'],
                'x': kwargs['x'],
                'y': kwargs.get('y')
            }
        }
    
    elif algorithm == 'dsa':
        from .signatures import dsa_sign_file, dsa_generate_keys
        
        if 'x' not in kwargs:
            p, q, g, x, y = dsa_generate_keys()
            kwargs.update({'p': p, 'q': q, 'g': g, 'x': x, 'y': y})
        
        dsa_sign_file(filepath, signature_path, kwargs['p'], kwargs['q'], kwargs['g'], kwargs['x'],
                     kwargs.get('hash_algo', 'sha256'))
        
        return {
            'algorithm': 'dsa',
            'signature_path': signature_path,
            'keys': {
                'p': kwargs['p'],
                'q': kwargs['q'],
                'g': kwargs['g'],
                'x': kwargs['x'],
                'y': kwargs.get('y')
            }
        }
    
    else:
        raise ValueError(f"Неподдерживаемый алгоритм подписи: {algorithm}")
