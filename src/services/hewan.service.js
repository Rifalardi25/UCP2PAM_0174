const { db } = require('../models');
const { Op } = require('sequelize');

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await db.Hewan.create(payload, { transaction: t });
      
      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll(search = '') {
    const whereClause = {};

    if (search && search.trim() !== '') {
      const keyword = search.trim();
      const orConditions = [
        { nama: { [Op.like]: `%${keyword}%` } },
        { jenis: { [Op.like]: `%${keyword}%` } }
      ];

      if (['tersedia', 'terjual'].includes(keyword.toLowerCase())) {
        orConditions.push({ status: keyword.toLowerCase() });
      }

      whereClause[Op.or] = orConditions;
    }

    return await db.Hewan.findAll({
      where: whereClause,
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) throw new Error('Hewan tidak ditemukan');
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t); 
      
      const updatedHewan = await hewan.update(payload, { transaction: t });
      
      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });
      
      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;