from setuptools import find_packages, setup

setup(
    name="secure-keygen",
    version="1.0.0",
    description=(
        "A professionally structured Python application for generating "
        "regular secure random keys, symmetric (AES) keys, asymmetric "
        "(RSA) key pairs, and salted hash values (SHA-256/SHA-512)."
    ),
    packages=find_packages(exclude=("tests", "tests.*")),
    install_requires=[
        "cryptography>=42.0.0",
    ],
    python_requires=">=3.8",
    entry_points={
        "console_scripts": [
            "secure-keygen=secure_keygen.app:main",
        ],
    },
)
