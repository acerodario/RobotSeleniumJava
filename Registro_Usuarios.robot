*** Settings ***
Library           SeleniumLibrary
Library           ScreenCapLibrary
Library           DataDriver    file=pruebarobot.xlsx  sheet_name=Sheet1

*** Variables ***
${BROWSER}        chrome
${URL}            http://localhost:5173/

*** Test Cases ***
Registrar Usuarios desde Excel
    [Template]    Registrar Usuario con Datos del Excel
    ${Cedula}    ${Nombre}    ${Primer Apellido}    ${Segundo Apellido}    ${Fecha de nacimiento}    ${Telefono}    ${Correo electronico}    ${Contraseña}    ${Confirmar contraseña}

*** Keywords ***
Registrar Usuario con Datos del Excel
    [Arguments]    ${Cedula}    ${Nombre}    ${Primer Apellido}    ${Segundo Apellido}    ${Fecha de nacimiento}    ${Telefono}    ${Correo electronico}    ${Contraseña}    ${Confirmar contraseña}
    Iniciar Grabación de Video
    Abrir el navegador y cargar la página
    Navegar a Registro
    Llenar Formulario de Registro    ${Cedula}    ${Nombre}    ${Primer Apellido}    ${Segundo Apellido}    ${Fecha de nacimiento}    ${Telefono}    ${Correo electronico}    ${Contraseña}    ${Confirmar contraseña}
    Confirmar Registro
    Cerrar Navegador

Iniciar Grabación de Video
    Start Video Recording    output=registro_video.mp4

Abrir el navegador y cargar la página
    Open Browser    ${URL}    ${BROWSER}
    Maximize Browser Window

Navegar a Registro
    Wait Until Element Is Visible    xpath=//a[@class='nav-link dropdown-toggle']    timeout=10s
    Click Element    xpath=//a[@class='nav-link dropdown-toggle']
    Sleep    2s
    Wait Until Element Is Visible    xpath=//a[@class='dropdown-item' and @data-bs-target='#registro']    timeout=10s
    Click Element    xpath=//a[@class='dropdown-item' and @data-bs-target='#registro']
    Sleep    2s

Llenar Formulario de Registro
    [Arguments]    ${Cedula}    ${Nombre}    ${Primer Apellido}    ${Segundo Apellido}    ${Fecha de nacimiento}    ${Telefono}    ${Correo electronico}    ${Contraseña}    ${Confirmar contraseña}
    Wait Until Element Is Visible    id=inputCedula    timeout=10s
    Input Text    id=inputCedula    ${Cedula}
    Input Text    id=inputNombre    ${Nombre}
    Input Text    id=inputApellido1    ${Primer Apellido}
    Input Text    id=inputApellido2    ${Segundo Apellido}
    Input Text    id=inputFechaNac    ${Fecha de nacimiento}
    Input Text    id=inputTelefono    ${Telefono}
    Input Text    id=inputCorreo    ${Correo electronico}
    Input Text    id=inputContraseña1    ${Contraseña}
    Input Text    id=inputContraseña2    ${Confirmar contraseña}
    Sleep    2s
    Click Element    xpath=//button[@type='submit' and text()='Registrar']

Confirmar Registro
    Wait Until Element Is Visible    xpath=//button[contains(text(),'OK')]    timeout=10s
    Click Element    xpath=//button[contains(text(),'OK')]
    Sleep    3s

Cerrar Navegador
    Stop Video Recording
    Close Browser