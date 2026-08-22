import ExcelJS from 'exceljs';

/** Exporta el mismo payload que ya se ve en /estadisticas a un .xlsx (Fase 6 del informe). */
export async function exportarEstadisticasExcel(data, filtros) {
  const wb = new ExcelJS.Workbook();
  wb.creator = 'Sistema de gestión de seguros';
  wb.created = new Date();

  const resumen = wb.addWorksheet('Resumen');
  resumen.columns = [
    { header: 'Indicador', key: 'k', width: 42 },
    { header: 'Valor', key: 'v', width: 18 },
  ];
  resumen.addRows([
    { k: 'Total de denuncias', v: data.totalFormularios },
    { k: 'Sin leer', v: data.formulariosNoLeidos },
    { k: 'Leídas', v: data.formulariosLeidos },
    { k: 'A revisión', v: data.formulariosEnRevision },
    { k: 'Siniestros abiertos', v: data.siniestrosAbiertos },
    { k: 'Siniestros cerrados', v: data.siniestrosCerrados },
    { k: '% Resuelto', v: data.porcentajeResuelto },
    { k: '% Esperando documentación', v: data.porcentajeDocumentacionSolicitada },
    { k: 'Tiempo promedio de resolución (minutos)', v: data.tiempoPromedioResolucionMinutos },
  ]);

  const porTipo = wb.addWorksheet('Por tipo');
  porTipo.columns = [
    { header: 'Tipo de siniestro', key: 'tipo', width: 30 },
    { header: 'Cantidad', key: 'cant', width: 14 },
  ];
  porTipo.addRows(Object.entries(data.formulariosPorTipo || {}).map(([tipo, cant]) => ({ tipo, cant })));

  const porFecha = wb.addWorksheet('Por día');
  porFecha.columns = [
    { header: 'Fecha', key: 'fecha', width: 16 },
    { header: 'Cantidad', key: 'cant', width: 14 },
  ];
  porFecha.addRows(
    Object.entries(data.formulariosPorFecha || {})
      .sort(([a], [b]) => a.localeCompare(b))
      .map(([fecha, cant]) => ({ fecha, cant }))
  );

  const ranking = wb.addWorksheet('Ranking clientes');
  ranking.columns = [
    { header: 'Cliente', key: 'nombre', width: 32 },
    { header: 'Denuncias', key: 'cant', width: 14 },
  ];
  ranking.addRows((data.rankingClientes || []).map((c) => ({ nombre: c.clienteNombre, cant: c.cantidadFormularios })));

  const tiempos = wb.addWorksheet('Tiempo de lectura');
  tiempos.columns = [
    { header: 'Empleado', key: 'email', width: 32 },
    { header: 'Leídos', key: 'cant', width: 12 },
    { header: 'Promedio (min)', key: 'prom', width: 18 },
  ];
  tiempos.addRows(
    (data.tiempoPromedioLecturaPorEmpleado || []).map((t) => ({
      email: t.empleadoEmail,
      cant: t.cantidadLeidos,
      prom: t.promedioMinutos,
    }))
  );

  const porEmpleado = wb.addWorksheet('Siniestros por empleado');
  porEmpleado.columns = [
    { header: 'Empleado', key: 'email', width: 32 },
    { header: 'Asignados', key: 'cant', width: 14 },
  ];
  porEmpleado.addRows((data.siniestrosPorEmpleado || []).map((e) => ({ email: e.empleadoEmail, cant: e.cantidadAsignados })));

  const vencen = wb.addWorksheet('Pólizas por vencer');
  vencen.columns = [
    { header: 'N° póliza', key: 'num', width: 20 },
    { header: 'Cliente', key: 'cliente', width: 32 },
    { header: 'Vence', key: 'fecha', width: 14 },
  ];
  vencen.addRows((data.polizasProximasAVencer || []).map((p) => ({ num: p.numeroPoliza, cliente: p.clienteNombre, fecha: p.fechaFin })));

  wb.eachSheet((sheet) => {
    sheet.getRow(1).font = { bold: true };
  });

  const buffer = await wb.xlsx.writeBuffer();
  const blob = new Blob([buffer], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  const sufijo = filtros?.desde || filtros?.hasta ? `_${filtros.desde || 'inicio'}_a_${filtros.hasta || 'hoy'}` : '';
  link.download = `estadisticas${sufijo}.xlsx`;
  document.body.appendChild(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 10000);
}
