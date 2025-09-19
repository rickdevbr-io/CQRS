#!/usr/bin/env python3
"""
Script para inicializar o projeto CQRS Banking
"""

import subprocess
import sys
import os
import time

def run_command(command, description):
    """Executa um comando e retorna o resultado"""
    print(f"\n🔄 {description}...")
    try:
        result = subprocess.run(command, shell=True, check=True, 
                              capture_output=True, text=True)
        print(f"✅ {description} concluído com sucesso!")
        if result.stdout:
            print(result.stdout)
        return True
    except subprocess.CalledProcessError as e:
        print(f"❌ Erro ao {description.lower()}: {e}")
        if e.stdout:
            print("STDOUT:", e.stdout)
        if e.stderr:
            print("STDERR:", e.stderr)
        return False

def check_java_version():
    """Verifica se Java 21 está instalado"""
    try:
        result = subprocess.run(['java', '-version'], capture_output=True, text=True)
        output = result.stderr  # java -version escreve no stderr
        if '21' in output or 'openjdk 21' in output:
            print("✅ Java 21 encontrado!")
            return True
        else:
            print("❌ Java 21 não encontrado. Por favor, instale Java 21.")
            return False
    except FileNotFoundError:
        print("❌ Java não encontrado. Por favor, instale Java 21.")
        return False

def start_redis():
    """Tenta iniciar o Redis se não estiver rodando"""
    print("\n🔄 Verificando Redis...")
    try:
        # Tenta conectar no Redis
        subprocess.run(['redis-cli', 'ping'], check=True, 
                      capture_output=True, timeout=5)
        print("✅ Redis já está rodando!")
        return True
    except (subprocess.CalledProcessError, subprocess.TimeoutExpired, FileNotFoundError):
        print("⚠️  Redis não encontrado ou não está rodando.")
        print("💡 O projeto usará Redis embarcado para testes.")
        return False

def main():
    """Função principal"""
    print("🚀 Iniciando projeto CQRS Banking - Santander")
    print("=" * 50)
    
    # Verifica Java 21
    if not check_java_version():
        sys.exit(1)
    
    # Verifica Redis (opcional)
    start_redis()
    
    # Compila o projeto
    if not run_command("mvn clean compile", "Compilando o projeto"):
        sys.exit(1)
    
    # Executa os testes
    if not run_command("mvn test", "Executando testes"):
        print("⚠️  Alguns testes falharam, mas continuando...")
    
    # Inicia a aplicação
    print("\n🎯 Iniciando a aplicação Spring Boot...")
    print("📋 Endpoints disponíveis:")
    print("   • POST /api/auth/register - Cadastro de usuário")
    print("   • POST /api/auth/login - Login")
    print("   • POST /api/commands/deposit - Depósito")
    print("   • POST /api/commands/payment - Pagamento")
    print("   • GET /api/queries/balance - Consulta saldo")
    print("   • GET /h2-console - Console H2 Database")
    print("\n🌐 Aplicação será iniciada em: http://localhost:8080")
    print("=" * 50)
    
    try:
        subprocess.run(["mvn", "spring-boot:run"], check=True)
    except KeyboardInterrupt:
        print("\n\n👋 Aplicação finalizada pelo usuário.")
    except subprocess.CalledProcessError as e:
        print(f"\n❌ Erro ao iniciar a aplicação: {e}")
        sys.exit(1)

if __name__ == "__main__":
    main()
